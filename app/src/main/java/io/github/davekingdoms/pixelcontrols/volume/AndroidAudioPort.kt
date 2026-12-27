package io.github.davekingdoms.pixelcontrols.volume

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioManager
import io.github.davekingdoms.pixelcontrols.log.Logger

class AndroidAudioPort(private val context: Context) : AudioPort {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private var onChange: ((VolumeStream?) -> Unit)? = null

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // Aliased streams (system, accessibility, ...) send the broadcast too.
            val stream = VolumeStream.fromAndroidType(intent.getIntExtra(EXTRA_STREAM_TYPE, -1))
            if (stream != null) onChange?.invoke(stream)
        }
    }

    private val modeListener = AudioManager.OnModeChangedListener { onChange?.invoke(null) }

    override val mode: Int
        get() = audioManager.mode

    override fun readStream(stream: VolumeStream) = StreamState(
        volume = audioManager.getStreamVolume(stream.androidType),
        min = audioManager.getStreamMinVolume(stream.androidType),
        max = audioManager.getStreamMaxVolume(stream.androidType),
        muted = audioManager.isStreamMute(stream.androidType),
    )

    override fun adjust(stream: VolumeStream, direction: VolumeDirection) {
        val adjustment = when (direction) {
            VolumeDirection.RAISE -> AudioManager.ADJUST_RAISE
            VolumeDirection.LOWER -> AudioManager.ADJUST_LOWER
        }
        // flags = 0: no FLAG_SHOW_UI, so HyperOS does not draw its own panel.
        audioManager.adjustStreamVolume(stream.androidType, adjustment, 0)
    }

    override fun startListening(onChange: (VolumeStream?) -> Unit) {
        if (this.onChange != null) return
        this.onChange = onChange
        // Exported: the sender is the system, not this app.
        context.registerReceiver(
            volumeReceiver,
            IntentFilter(VOLUME_CHANGED_ACTION),
            Context.RECEIVER_EXPORTED,
        )
        audioManager.addOnModeChangedListener(context.mainExecutor, modeListener)
        Logger.d { "audio listeners registered" }
    }

    override fun stopListening() {
        if (onChange == null) return
        onChange = null
        context.unregisterReceiver(volumeReceiver)
        audioManager.removeOnModeChangedListener(modeListener)
    }

    private companion object {
        // Not in the public SDK (D-016): names copied from the AOSP AudioManager.
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        const val EXTRA_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
    }
}
