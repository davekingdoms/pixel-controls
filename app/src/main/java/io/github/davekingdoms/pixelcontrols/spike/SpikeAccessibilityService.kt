package io.github.davekingdoms.pixelcontrols.spike

import android.accessibilityservice.AccessibilityService
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.display.DisplayManager
import android.media.AudioManager
import android.os.PowerManager
import android.util.Log
import android.view.Display
import android.view.InputDevice
import android.view.KeyEvent
import android.view.accessibility.AccessibilityEvent

/**
 * Throwaway service for spike 1.B.2 (branch spike/1.B.2, never merged).
 *
 * It answers these questions through logcat (tag "PixelControls"):
 * (a) can the service be enabled at all (onServiceConnected is logged);
 * (b) does onKeyEvent receive the volume keys;
 * (c) does consuming the event suppress the HyperOS volume popup;
 * (d) does adjustStreamVolume(flags = 0) change the volume without system UI;
 * (e) screen-off delivery, rotation, Focus Keyboard, key repeat;
 * (h) does the hidden VOLUME_CHANGED_ACTION broadcast arrive; real stream ranges.
 */
class SpikeAccessibilityService : AccessibilityService() {

    private lateinit var audioManager: AudioManager
    private lateinit var powerManager: PowerManager
    private lateinit var displayManager: DisplayManager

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
        }

        // Consume both DOWN and UP, or neither: never leave the system an UP without a DOWN.
        return consume
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) = Unit

    override fun onInterrupt() = Unit

    override fun onDestroy() {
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
