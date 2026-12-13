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

    // Spike 1.B.5: Compose popup; null strategy = legacy View panel from 1.B.2.
    private lateinit var composeOverlay: SpikeComposeOverlay
    private var useCompose = true
    private var timeoutMs = PANEL_TIMEOUT_MS
    private val composeHideRunnable = Runnable {
        composeOverlay.hide()
        afterHide()
    }

    // Cycle mode: after `cycleSize` fresh shows, switch to the next strategy.
    private var cycleSize = 0
    private var showsInRound = 0
    private var currentStrategy = "ADD_REMOVE"

    // adb shell am broadcast -a <SPIKE_CONFIG> --es strategy ADD_REMOVE --el timeout 1500
    private val configReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            intent.getStringExtra("strategy")?.let { applyStrategy(it) }
            if (intent.hasExtra("cycle")) {
                cycleSize = intent.getIntExtra("cycle", 0)
                showsInRound = 0
                Log.i(TAG, "[1.B.5] cycle=$cycleSize shows per strategy, order=$CYCLE_ORDER")
            }
            if (intent.hasExtra("timeout")) {
                timeoutMs = intent.getLongExtra("timeout", PANEL_TIMEOUT_MS)
                Log.i(TAG, "[1.B.5] timeout=$timeoutMs ms")
            }
        }
    }

    // Hidden (@hide) broadcast sent by AudioService on every volume change.
    private val volumeChangedReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            val stream = intent.getIntExtra(EXTRA_STREAM_TYPE, -1)
            val value = intent.getIntExtra(EXTRA_VOLUME_VALUE, -1)
            val previous = intent.getIntExtra(EXTRA_PREV_VOLUME_VALUE, -1)
            Log.d(TAG, "(h) VOLUME_CHANGED stream=${streamName(stream)} $previous -> $value")
        }
    }

    private fun applyStrategy(name: String) {
        handler.removeCallbacks(composeHideRunnable)
        if (useCompose) composeOverlay.hide() else hidePanel()
        currentStrategy = name
        showsInRound = 0
        if (name == "VIEWS") {
            useCompose = false
            composeOverlay.destroy()
            composeOverlay = SpikeComposeOverlay(this, windowManager)
            Log.i(TAG, "[1.B.5] strategy=VIEWS (legacy panel)")
        } else {
            useCompose = true
            composeOverlay.setStrategy(SpikeComposeOverlay.Strategy.valueOf(name))
        }
    }

    private fun afterHide() {
        if (cycleSize <= 0 || showsInRound < cycleSize) return
        val next = CYCLE_ORDER.indexOf(currentStrategy) + 1
        if (next >= CYCLE_ORDER.size) {
            cycleSize = 0
            Log.i(TAG, "[1.B.5] cycle finished")
        } else {
            applyStrategy(CYCLE_ORDER[next])
        }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        audioManager = getSystemService(AudioManager::class.java)
        powerManager = getSystemService(PowerManager::class.java)
        displayManager = getSystemService(DisplayManager::class.java)
        windowManager = getSystemService(WindowManager::class.java)

        Log.i(TAG, "(a) service connected")
        composeOverlay = SpikeComposeOverlay(this, windowManager)
        composeOverlay.prepare()
        registerReceiver(configReceiver, IntentFilter(SPIKE_CONFIG_ACTION), RECEIVER_EXPORTED)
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

        val receivedAt = SystemClock.uptimeMillis()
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
            Log.d(
                TAG,
                "(d) ${streamName(stream)} $before -> $after " +
                    "(key->service ${receivedAt - event.eventTime} ms, " +
                    "adjust ${SystemClock.uptimeMillis() - receivedAt} ms)",
            )
            val fresh = if (useCompose) !composeOverlay.isShown else panel == null
            if (fresh) showsInRound++
            if (useCompose) {
                composeOverlay.show(event.eventTime, after)
                handler.removeCallbacks(composeHideRunnable)
                handler.postDelayed(composeHideRunnable, timeoutMs)
            } else {
                showPanel(event.eventTime)
            }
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
        handler.postDelayed(hideRunnable, timeoutMs)
    }

    private fun hidePanel() {
        handler.removeCallbacks(hideRunnable)
        val wasShown = panel != null
        panel?.let { runCatching { windowManager.removeView(it) } }
        panel = null
        if (wasShown && !useCompose) handler.post { afterHide() }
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
        handler.removeCallbacks(composeHideRunnable)
        if (::composeOverlay.isInitialized) composeOverlay.destroy()
        runCatching { unregisterReceiver(configReceiver) }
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
        val CYCLE_ORDER = listOf("VIEWS", "REBUILD", "ADD_REMOVE", "VISIBILITY", "CONTENT")
        const val SPIKE_CONFIG_ACTION = "io.github.davekingdoms.pixelcontrols.SPIKE_CONFIG"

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
