package io.github.davekingdoms.pixelcontrols.overlay

import android.annotation.SuppressLint
import android.content.Context
import android.content.res.Configuration
import android.graphics.PixelFormat
import android.graphics.Rect
import android.graphics.Region
import android.os.SystemClock
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewTreeObserver
import android.view.WindowManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import io.github.davekingdoms.pixelcontrols.log.Logger

/**
 * Hosts Compose content in a `TYPE_ACCESSIBILITY_OVERLAY` window on the right
 * edge of the screen. Main thread only.
 *
 * There is a single ComposeView: the window is added and removed at every
 * appearance, while the composition is kept (strategy ADD_REMOVE, D-019). While
 * hidden there is no window at all, so nothing can intercept touches.
 *
 * The window is larger than the panel, to leave room for the shadow and for the
 * parts that grow. The content tells where the panel is with [setTouchableBounds]:
 * the touches around it reach the app below.
 *
 * @param context the accessibility service: its token allows this window type.
 */
class OverlayWindowHost(
    private val name: String,
    context: Context,
    owner: OverlayLifecycleOwner,
    private val onOutsideTouch: () -> Unit,
    content: @Composable () -> Unit,
) : OverlayWindow {
    private enum class Mode { DETACHED, PREWARMING, SHOWN }

    private val windowManager = context.getSystemService(WindowManager::class.java)
    private var mode = Mode.DETACHED

    /** When the pending appearance was requested, or null once it has been drawn. */
    private var pendingShowAt: Long? = null

    /** In window pixels, or null while the whole window takes the touches. */
    private var touchableBounds: Rect? = null

    /** Rebuilds the content with the new resources: theme, palette, density. */
    private var configurationVersion by mutableIntStateOf(0)

    @SuppressLint("ClickableViewAccessibility") // Only ACTION_OUTSIDE, which is not a click.
    private val view = ComposeView(context).apply {
        owner.attachTo(this)
        // By default the composition would be disposed at every removeView.
        setViewCompositionStrategy(
            ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner.lifecycle),
        )
        setOnTouchListener { _, event ->
            if (event.actionMasked == MotionEvent.ACTION_OUTSIDE) onOutsideTouch()
            false
        }
        addOnAttachStateChangeListener(object : View.OnAttachStateChangeListener {
            // Each window has its own region: a new one starts without it.
            override fun onViewAttachedToWindow(view: View) = applyTouchableBounds()

            override fun onViewDetachedFromWindow(view: View) = Unit
        })
        setContent {
            key(configurationVersion) { content() }
        }
    }

    private val drawListener = ViewTreeObserver.OnDrawListener(::onDraw)
    private val endPrewarm = Runnable {
        if (mode == Mode.PREWARMING) {
            detach()
            Logger.d { "$name: prewarmed" }
        }
    }

    /**
     * Draws the content once in an invisible window, so that the slow first
     * composition is paid now and not at the first key press.
     */
    fun prewarm() {
        if (mode != Mode.DETACHED) return
        if (attach(visible = false)) {
            mode = Mode.PREWARMING
            // In case the invisible window is never drawn.
            view.postDelayed(endPrewarm, PREWARM_TIMEOUT_MS)
        }
    }

    override fun show(requestedAt: Long) {
        when (mode) {
            Mode.SHOWN -> return
            Mode.DETACHED -> {
                pendingShowAt = requestedAt
                if (attach(visible = true)) mode = Mode.SHOWN else pendingShowAt = null
            }
            Mode.PREWARMING -> {
                view.removeCallbacks(endPrewarm)
                pendingShowAt = requestedAt
                windowManager.updateViewLayout(view, layoutParams(visible = true))
                // The window alone changes: ask for a frame, to measure it.
                view.invalidate()
                mode = Mode.SHOWN
            }
        }
    }

    override fun hide() {
        if (mode == Mode.SHOWN) detach()
    }

    fun setTouchableBounds(bounds: Rect) {
        if (bounds == touchableBounds) return
        touchableBounds = bounds
        applyTouchableBounds()
    }

    fun onConfigurationChanged(newConfig: Configuration) {
        // The system updates only the views that are in a window.
        if (mode == Mode.DETACHED) view.dispatchConfigurationChanged(newConfig)
        configurationVersion++
    }

    /** Removes the window for good, before the lifecycle owner is destroyed. */
    fun destroy() {
        view.removeCallbacks(endPrewarm)
        if (mode != Mode.DETACHED) detach()
    }

    private fun applyTouchableBounds() {
        val bounds = touchableBounds ?: return
        // Null while the view is not in a window.
        view.rootSurfaceControl?.setTouchableRegion(Region(bounds))
    }

    private fun attach(visible: Boolean): Boolean {
        // After a detach the view gets a new observer: the listener added to the
        // previous one no longer fires (found in spike 1.B.5).
        view.viewTreeObserver.addOnDrawListener(drawListener)
        return try {
            windowManager.addView(view, layoutParams(visible))
            true
        } catch (error: WindowManager.BadTokenException) {
            // The system is disconnecting the service.
            Logger.e("$name: window refused", error)
            false
        }
    }

    private fun detach() {
        mode = Mode.DETACHED
        pendingShowAt = null
        try {
            windowManager.removeViewImmediate(view)
        } catch (error: IllegalArgumentException) {
            // The system already removed the window together with the service.
            Logger.w("$name: window already gone", error)
        }
    }

    private fun onDraw() {
        when (mode) {
            // Windows cannot be changed while they draw: wait for the next message.
            Mode.PREWARMING -> {
                view.removeCallbacks(endPrewarm)
                view.post(endPrewarm)
            }
            Mode.SHOWN -> pendingShowAt?.let { requestedAt ->
                pendingShowAt = null
                Logger.d { "$name: service->draw=${SystemClock.uptimeMillis() - requestedAt} ms" }
            }
            Mode.DETACHED -> Unit
        }
    }

    private fun layoutParams(visible: Boolean) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        // The app below keeps the focus and receives the touches outside the
        // panel; this window only learns that they happened (cases 7 and 10).
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
            WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
            (if (visible) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
        alpha = if (visible) 1f else 0f
        title = "PixelControls:$name"
    }

    private companion object {
        const val PREWARM_TIMEOUT_MS = 2_000L
    }
}
