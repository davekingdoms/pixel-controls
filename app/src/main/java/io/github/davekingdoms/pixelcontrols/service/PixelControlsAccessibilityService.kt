package io.github.davekingdoms.pixelcontrols.service

import android.accessibilityservice.AccessibilityService
import android.content.Intent
import android.content.res.Configuration
import android.os.PowerManager
import android.os.SystemClock
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent
import android.view.accessibility.AccessibilityManager
import io.github.davekingdoms.pixelcontrols.AppContainer
import io.github.davekingdoms.pixelcontrols.PixelControlsApp
import io.github.davekingdoms.pixelcontrols.log.Logger
import io.github.davekingdoms.pixelcontrols.overlay.OverlayController
import io.github.davekingdoms.pixelcontrols.overlay.OverlayLifecycleOwner
import io.github.davekingdoms.pixelcontrols.overlay.OverlayWindowHost
import io.github.davekingdoms.pixelcontrols.system.SystemPalette
import io.github.davekingdoms.pixelcontrols.ui.theme.PixelControlsTheme
import io.github.davekingdoms.pixelcontrols.ui.volume.PlaceholderPopup
import io.github.davekingdoms.pixelcontrols.volume.VolumeKeyHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel

/**
 * The only service of the app (D-003). It stays thin: it receives the system
 * callbacks and hands them to plain classes that can be tested without a device.
 */
class PixelControlsAccessibilityService : AccessibilityService() {
    private val container: AppContainer
        get() = (application as PixelControlsApp).container

    /** What exists only while the service is connected. */
    private class Connection(
        val scope: CoroutineScope,
        val keyHandler: VolumeKeyHandler,
        val overlay: OverlayController,
        val popup: OverlayWindowHost,
        val lifecycleOwner: OverlayLifecycleOwner,
    )

    private var connection: Connection? = null

    /** Uptime of the last key event: start of the service->draw measure (DoD D5). */
    private var lastKeyAt = 0L

    override fun onServiceConnected() {
        super.onServiceConnected()
        // The system may call this again without an unbind in between.
        disconnect()

        val audio = container.audioRepository
        val powerManager = getSystemService(PowerManager::class.java)
        val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
        audio.start()

        val lifecycleOwner = OverlayLifecycleOwner()
        val popup = OverlayWindowHost(
            name = "popup",
            context = this,
            owner = lifecycleOwner,
            onOutsideTouch = { connection?.overlay?.dismiss() },
        ) {
            PixelControlsTheme { PlaceholderPopup(audio.state) }
        }
        val overlay = OverlayController(scope, popup, ::autoDismissMs)
        connection = Connection(
            scope = scope,
            keyHandler = VolumeKeyHandler(
                scope = scope,
                isScreenOn = powerManager::isInteractive,
                onStep = {
                    audio.adjustActiveStream(it)
                    overlay.onVolumeKey(requestedAt = lastKeyAt)
                },
            ),
            overlay = overlay,
            popup = popup,
            lifecycleOwner = lifecycleOwner,
        )
        popup.prewarm()
        container.serviceMonitor.onConnected()
        Logger.i { "service connected" }
        Logger.i { "streams ${audio.state.value.streams}" }
        SystemPalette.log(this)
    }

    /** Must answer quickly: the system holds the event until this returns. No I/O here. */
    override fun onKeyEvent(event: KeyEvent): Boolean {
        val receivedAt = SystemClock.uptimeMillis()
        lastKeyAt = receivedAt
        val consumed = connection?.keyHandler?.onKey(event.keyCode, event.action) ?: false
        // Only the volume keys are logged: the filter also sees every other key,
        // including what is typed on a physical keyboard.
        if (event.keyCode == KeyEvent.KEYCODE_VOLUME_UP ||
            event.keyCode == KeyEvent.KEYCODE_VOLUME_DOWN
        ) {
            Logger.d {
                "key ${KeyEvent.keyCodeToString(event.keyCode)} action=${event.action} " +
                    "repeat=${event.repeatCount} consumed=$consumed " +
                    "key->service=${receivedAt - event.eventTime} ms " +
                    "handled=${SystemClock.uptimeMillis() - receivedAt} ms"
            }
        }
        return consumed
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        connection?.popup?.onConfigurationChanged(newConfig)
        // A new wallpaper palette arrives as a configuration change.
        SystemPalette.log(this)
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onUnbind(intent: Intent?): Boolean {
        disconnect()
        return super.onUnbind(intent)
    }

    override fun onDestroy() {
        disconnect()
        super.onDestroy()
    }

    /** The chosen duration, longer if the user asked Android for more time to react. */
    private fun autoDismissMs(): Long {
        val chosen = container.settingsRepository.settings.value.autoDismissMs
        return getSystemService(AccessibilityManager::class.java)
            .getRecommendedTimeoutMillis(chosen, AccessibilityManager.FLAG_CONTENT_CONTROLS)
            .toLong()
    }

    /** Releases everything; safe to call more than once. */
    private fun disconnect() {
        val current = connection ?: return
        connection = null
        current.keyHandler.stop()
        current.overlay.dismiss()
        current.popup.destroy()
        current.lifecycleOwner.destroy()
        current.scope.cancel()
        container.audioRepository.stop()
        container.serviceMonitor.onDisconnected()
        Logger.i { "service disconnected" }
    }
}
