package io.github.davekingdoms.pixelcontrols.spike

import android.content.Context
import android.graphics.PixelFormat
import android.os.SystemClock
import android.util.Log
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner

/**
 * Spike 1.B.5: Compose popup in a TYPE_ACCESSIBILITY_OVERLAY window, with
 * interchangeable show/hide strategies so that key->draw can be compared.
 */
class SpikeComposeOverlay(
    private val context: Context,
    private val windowManager: WindowManager,
) {

    enum class Strategy {
        /** New ComposeView + addView on every show, removeView on hide (worst case). */
        REBUILD,

        /** One ComposeView kept alive (composition survives detach); addView/removeView. */
        ADD_REMOVE,

        /** Window always attached; root view VISIBLE/GONE, NOT_TOUCHABLE while hidden. */
        VISIBILITY,

        /** Window always attached and visible; content emitted or not by Compose state. */
        CONTENT,
    }

    var strategy = Strategy.ADD_REMOVE
        private set

    private val owner = OverlayOwner()
    private var view: ComposeView? = null
    private var attached = false
    private var shown = false
    val isShown: Boolean get() = shown
    private var pendingKeyTime = 0L
    private var pendingShowTime = 0L

    private var contentVisible by mutableStateOf(false)
    private var volume by mutableIntStateOf(0)

    fun setStrategy(newStrategy: Strategy) {
        destroyWindow()
        strategy = newStrategy
        Log.i(TAG, "[1.B.5] strategy=$strategy")
        prepare()
    }

    /** Pre-creates whatever the strategy allows before the first key press. */
    fun prepare() {
        when (strategy) {
            Strategy.REBUILD -> Unit
            Strategy.ADD_REMOVE -> ensureView()
            Strategy.VISIBILITY -> {
                ensureView().visibility = View.GONE
                attach(touchable = false)
            }
            Strategy.CONTENT -> {
                ensureView()
                contentVisible = false
                attach(touchable = false)
            }
        }
    }

    fun show(keyEventTime: Long, newVolume: Int) {
        volume = newVolume
        if (shown) return
        shown = true
        pendingKeyTime = keyEventTime
        pendingShowTime = SystemClock.uptimeMillis()
        when (strategy) {
            Strategy.REBUILD -> {
                view = createView()
                attach(touchable = true)
            }
            Strategy.ADD_REMOVE -> attach(touchable = true)
            Strategy.VISIBILITY -> {
                ensureView().visibility = View.VISIBLE
                setTouchable(true)
            }
            Strategy.CONTENT -> {
                contentVisible = true
                setTouchable(true)
            }
        }
    }

    fun hide() {
        if (!shown) return
        shown = false
        when (strategy) {
            Strategy.REBUILD -> {
                detach()
                view = null
            }
            Strategy.ADD_REMOVE -> detach()
            Strategy.VISIBILITY -> {
                view?.visibility = View.GONE
                setTouchable(false)
            }
            Strategy.CONTENT -> {
                contentVisible = false
                setTouchable(false)
            }
        }
    }

    fun destroy() {
        destroyWindow()
        owner.destroy()
    }

    private fun destroyWindow() {
        detach()
        view?.disposeComposition()
        view = null
        shown = false
    }

    // Measures key->draw on the first frame after show(). A detached view keeps
    // its old ViewTreeObserver, so the listener is re-added before every addView.
    private val drawListener = android.view.ViewTreeObserver.OnDrawListener {
        if (pendingKeyTime > 0) {
            val now = SystemClock.uptimeMillis()
            Log.d(
                TAG,
                "[1.B.5] $strategy key->draw ${now - pendingKeyTime} ms " +
                    "(show->draw ${now - pendingShowTime} ms)",
            )
            pendingKeyTime = 0
        }
    }

    private fun ensureView(): ComposeView = view ?: createView().also { view = it }

    private fun createView(): ComposeView {
        val start = SystemClock.uptimeMillis()
        val composeView = ComposeView(context).apply {
            setViewTreeLifecycleOwner(owner)
            setViewTreeSavedStateRegistryOwner(owner)
            // Keep the composition while the view is detached (ADD_REMOVE).
            setViewCompositionStrategy(
                ViewCompositionStrategy.DisposeOnLifecycleDestroyed(owner.lifecycle),
            )
            setContent { Popup() }
        }
        Log.d(TAG, "[1.B.5] ComposeView created in ${SystemClock.uptimeMillis() - start} ms")
        return composeView
    }

    @Composable
    private fun Popup() {
        MaterialTheme(colorScheme = dynamicDarkColorScheme(context)) {
            // CONTENT strategy: emit nothing while hidden; others always emit.
            if (strategy != Strategy.CONTENT || contentVisible) {
                Surface(
                    shape = RoundedCornerShape(28.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    shadowElevation = 6.dp,
                ) {
                    Column(Modifier.padding(16.dp).width(220.dp)) {
                        Text("Media", style = MaterialTheme.typography.titleSmall)
                        Slider(value = volume / 160f, onValueChange = {})
                        Text("$volume / 160", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }

    private fun attach(touchable: Boolean) {
        val v = view ?: return
        if (attached) return
        val start = SystemClock.uptimeMillis()
        v.viewTreeObserver.addOnDrawListener(drawListener)
        windowManager.addView(v, params(touchable))
        attached = true
        Log.d(TAG, "[1.B.5] addView took ${SystemClock.uptimeMillis() - start} ms")
    }

    private fun detach() {
        val v = view ?: return
        if (!attached) return
        runCatching { windowManager.removeView(v) }
        attached = false
    }

    private fun setTouchable(touchable: Boolean) {
        val v = view ?: return
        if (!attached) return
        windowManager.updateViewLayout(v, params(touchable))
    }

    private fun params(touchable: Boolean) = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
            (if (touchable) 0 else WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE),
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
        x = 48
    }

    /** Lifecycle and saved-state owner that a Service does not provide by itself. */
    private class OverlayOwner : SavedStateRegistryOwner {
        private val registry = LifecycleRegistry(this)
        private val savedState = SavedStateRegistryController.create(this)

        init {
            savedState.performAttach()
            savedState.performRestore(null)
            registry.currentState = Lifecycle.State.RESUMED
        }

        override val lifecycle: Lifecycle get() = registry
        override val savedStateRegistry: SavedStateRegistry get() = savedState.savedStateRegistry

        fun destroy() {
            registry.currentState = Lifecycle.State.DESTROYED
        }
    }

    private companion object {
        const val TAG = "PixelControls"
    }
}
