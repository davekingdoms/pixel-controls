package io.github.davekingdoms.pixelcontrols.spike

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Color
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.media.MediaRouter2
import android.os.Handler
import android.os.Looper
import android.os.PowerManager
import android.os.SystemClock
import android.provider.Settings
import android.util.Log
import android.view.Display
import android.view.Gravity
import android.view.InputDevice
import android.view.KeyEvent
import android.view.View
import android.view.WindowManager
import android.view.accessibility.AccessibilityEvent
import android.widget.Button
import android.widget.LinearLayout
import io.github.davekingdoms.pixelcontrols.MainActivity

/**
 * Throwaway service for spike 1.B.2 (branch spike/1.B.2, never merged).
 *
 * It answers these questions through logcat (tag "PixelControls"):
 * (a) can the service be enabled at all (onServiceConnected is logged);
 * (b) does onKeyEvent receive the volume keys;
 * (c) does consuming the event suppress the HyperOS volume popup;
 * (d) does adjustStreamVolume(flags = 0) change the volume without system UI;
 * (e) screen-off delivery, rotation, Focus Keyboard, key repeat;
 * (f) can a third-party app open the system output switcher;
 * (g) can the service start activities (sound settings, our own) from an overlay;
 * (h) does the hidden VOLUME_CHANGED_ACTION broadcast arrive; real stream ranges.
 * It also logs the key->draw time of a minimal overlay (preview of DoD D5).
 */
class SpikeAccessibilityService : AccessibilityService() {

    private lateinit var audioManager: AudioManager
    private lateinit var powerManager: PowerManager
    private lateinit var displayManager: DisplayManager
    private lateinit var windowManager: WindowManager

    private val handler = Handler(Looper.getMainLooper())
    private val hideRunnable = Runnable { hidePanel() }
    private var panel: View? = null
    private var pendingKeyTime = 0L

    // Hidden (@hide) broadcast sent by AudioService on every volume change.
    private val volumeChangedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val stream = intent.getIntExtra(EXTRA_STREAM_TYPE, -1)
            val value = intent.getIntExtra(EXTRA_VOLUME_VALUE, -1)
            val previous = intent.getIntExtra(EXTRA_PREV_VOLUME_VALUE, -1)
            Log.d(TAG, "(h) VOLUME_CHANGED stream=${streamName(stream)} $previous -> $value")
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        audioManager = getSystemService(AudioManager::class.java)
        powerManager = getSystemService(PowerManager::class.java)
        displayManager = getSystemService(DisplayManager::class.java)
        windowManager = getSystemService(WindowManager::class.java)

        Log.i(TAG, "(a) service connected")
        logStreamRanges()
        Log.i(TAG, "audio mode=${audioManager.mode} ringerMode=${audioManager.ringerMode}")

        // Exported: the sender is the system process, not our app.
        registerReceiver(
            volumeChangedReceiver,
            IntentFilter(VOLUME_CHANGED_ACTION),
            RECEIVER_EXPORTED,
        )
    }

    override fun onKeyEvent(event: KeyEvent): Boolean {
        val direction = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP -> AudioManager.ADJUST_RAISE
            KeyEvent.KEYCODE_VOLUME_DOWN -> AudioManager.ADJUST_LOWER
            else -> return false
        }

        val interactive = powerManager.isInteractive
        val rotation = displayManager.getDisplay(Display.DEFAULT_DISPLAY)?.rotation ?: -1
        val deviceName = InputDevice.getDevice(event.deviceId)?.name ?: "unknown"

        // Case 1: screen off -> let the system handle the key as it does today.
        val consume = interactive

        Log.d(
            TAG,
            "(b) key=${KeyEvent.keyCodeToString(event.keyCode)} " +
                "action=${actionName(event.action)} repeat=${event.repeatCount} " +
                "interactive=$interactive rotation=${rotation * 90} " +
                "device='$deviceName' (id=${event.deviceId}) consumed=$consume",
        )

        if (consume && event.action == KeyEvent.ACTION_DOWN) {
            val stream = AudioManager.STREAM_MUSIC
            val before = audioManager.getStreamVolume(stream)
            // flags = 0: no FLAG_SHOW_UI, so the system should not draw its panel.
            audioManager.adjustStreamVolume(stream, direction, 0)
            val after = audioManager.getStreamVolume(stream)
            Log.d(TAG, "(d) ${streamName(stream)} $before -> $after")
            showPanel(event.eventTime)
        }

        // Consume both DOWN and UP, or neither: never leave the system an UP without a DOWN.
        return consume
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    /** Shows the test panel (plain Views, no Compose) and restarts its 5 s timeout. */
    private fun showPanel(keyEventTime: Long) {
        if (panel == null) {
            pendingKeyTime = keyEventTime
            val view = buildPanel()
            windowManager.addView(view, panelParams())
            panel = view
        }
        handler.removeCallbacks(hideRunnable)
        handler.postDelayed(hideRunnable, PANEL_TIMEOUT_MS)
    }

    private fun hidePanel() {
        handler.removeCallbacks(hideRunnable)
        panel?.let { runCatching { windowManager.removeView(it) } }
        panel = null
    }

    private fun buildPanel(): View {
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(Color.DKGRAY)
            setPadding(24, 24, 24, 24)
        }
        layout.addView(panelButton("(g) Sound settings") { launchSoundSettings() })
        layout.addView(panelButton("(g) Pixel Controls") { launchOwnActivity() })
        layout.addView(panelButton("(f) Output switcher") { showOutputSwitcher() })

        // D5 preview: time from the key press to the first frame of the panel.
        layout.viewTreeObserver.addOnDrawListener {
            if (pendingKeyTime > 0) {
                Log.d(TAG, "key->draw ${SystemClock.uptimeMillis() - pendingKeyTime} ms")
                pendingKeyTime = 0
            }
        }
        return layout
    }

    private fun panelButton(label: String, onClick: () -> Unit) = Button(this).apply {
        text = label
        isAllCaps = false
        setOnClickListener {
            hidePanel()
            onClick()
        }
    }

    private fun panelParams() = WindowManager.LayoutParams(
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.WRAP_CONTENT,
        WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE,
        PixelFormat.TRANSLUCENT,
    ).apply {
        gravity = Gravity.END or Gravity.CENTER_VERTICAL
    }

    private fun launchSoundSettings() {
        val intent = Intent(Settings.ACTION_SOUND_SETTINGS)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        val target = intent.resolveActivity(packageManager)
        Log.d(TAG, "(g) ACTION_SOUND_SETTINGS resolves to ${target?.flattenToShortString()}")
        launch("(g) sound settings", intent)
    }

    private fun launchOwnActivity() {
        val intent = Intent(this, MainActivity::class.java)
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        launch("(g) own activity", intent)
    }

    private fun launch(label: String, intent: Intent) {
        // A blocked background launch fails silently: the system log
        // (ActivityTaskManager, "BAL") is the real check.
        runCatching { startActivity(intent) }
            .onSuccess { Log.d(TAG, "$label: startActivity returned") }
            .onFailure { Log.e(TAG, "$label: startActivity failed", it) }
    }

    private fun showOutputSwitcher() {
        // Public API since Android 14 (API 34).
        val shown = MediaRouter2.getInstance(this).showSystemOutputSwitcher()
        Log.d(TAG, "(f) showSystemOutputSwitcher returned $shown")
    }

    override fun onDestroy() {
        hidePanel()
        runCatching { unregisterReceiver(volumeChangedReceiver) }
        Log.i(TAG, "service destroyed")
        super.onDestroy()
    }

    private fun logStreamRanges() {
        for (stream in STREAMS) {
            Log.i(
                TAG,
                "(h) range ${streamName(stream)}: " +
                    "min=${audioManager.getStreamMinVolume(stream)} " +
                    "max=${audioManager.getStreamMaxVolume(stream)} " +
                    "current=${audioManager.getStreamVolume(stream)} " +
                    "muted=${audioManager.isStreamMute(stream)}",
            )
        }
    }

    private fun streamName(stream: Int) = when (stream) {
        AudioManager.STREAM_MUSIC -> "MUSIC"
        AudioManager.STREAM_VOICE_CALL -> "VOICE_CALL"
        AudioManager.STREAM_RING -> "RING"
        AudioManager.STREAM_NOTIFICATION -> "NOTIFICATION"
        AudioManager.STREAM_ALARM -> "ALARM"
        AudioManager.STREAM_SYSTEM -> "SYSTEM"
        AudioManager.STREAM_ACCESSIBILITY -> "ACCESSIBILITY"
        else -> "stream#$stream"
    }

    private fun actionName(action: Int) = when (action) {
        KeyEvent.ACTION_DOWN -> "DOWN"
        KeyEvent.ACTION_UP -> "UP"
        else -> "action#$action"
    }

    private companion object {
        const val TAG = "PixelControls"
        const val PANEL_TIMEOUT_MS = 5_000L

        // Not part of the public SDK: names copied from AOSP AudioManager.
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        const val EXTRA_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
        const val EXTRA_VOLUME_VALUE = "android.media.EXTRA_VOLUME_STREAM_VALUE"
        const val EXTRA_PREV_VOLUME_VALUE = "android.media.EXTRA_PREV_VOLUME_STREAM_VALUE"

        val STREAMS = intArrayOf(
            AudioManager.STREAM_MUSIC,
            AudioManager.STREAM_VOICE_CALL,
            AudioManager.STREAM_RING,
            AudioManager.STREAM_NOTIFICATION,
            AudioManager.STREAM_ALARM,
        )
    }
}
