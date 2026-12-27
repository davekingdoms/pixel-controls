package io.github.davekingdoms.pixelcontrols.volume

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Handler
import io.github.davekingdoms.pixelcontrols.log.Logger

class AndroidAudioPort(private val context: Context) : AudioPort {
    private val audioManager = context.getSystemService(AudioManager::class.java)
    private val notificationManager = context.getSystemService(NotificationManager::class.java)
    private var onChange: ((AudioChange) -> Unit)? = null

    private val volumeReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            // Aliased streams (system, accessibility, ...) send the broadcast too.
            val stream = VolumeStream.fromAndroidType(intent.getIntExtra(EXTRA_STREAM_TYPE, -1))
            if (stream != null) onChange?.invoke(AudioChange.Volume(stream))
        }
    }

    private val ringerReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            Logger.d { "ringer broadcast, dnd filter=$interruptionFilter" }
            onChange?.invoke(AudioChange.Ringer)
        }
    }

    private val modeListener =
        AudioManager.OnModeChangedListener { onChange?.invoke(AudioChange.AudioMode) }

    private val playbackCallback = object : AudioManager.AudioPlaybackCallback() {
        override fun onPlaybackConfigChanged(configs: List<AudioPlaybackConfiguration>) {
            val playing = configs.any(::isMedia)
            // Called for every player of every app, also for clicks and notifications.
            if (playing != lastReportedPlaying) {
                lastReportedPlaying = playing
                onChange?.invoke(AudioChange.Playback)
            }
        }
    }
    private var lastReportedPlaying: Boolean? = null

    private val interruptionFilter: Int
        get() = notificationManager.currentInterruptionFilter

    override val mode: Int
        get() = audioManager.mode

    override val ringerMode: RingerMode
        get() = when (audioManager.ringerMode) {
            AudioManager.RINGER_MODE_NORMAL -> RingerMode.SOUND
            else -> RingerMode.SILENT
        }

    // Without a privileged permission the system lists only the active players.
    override val isPlaying: Boolean
        get() = audioManager.activePlaybackConfigurations.any(::isMedia)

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

    override fun setVolume(stream: VolumeStream, volume: Int) {
        try {
            audioManager.setStreamVolume(stream.androidType, volume, 0)
        } catch (error: SecurityException) {
            // Ring and notifications at zero can mean "silent", which needs the access.
            Logger.w("Volume of $stream refused", error)
        }
    }

    override fun setRingerMode(mode: RingerMode): Boolean {
        if (!notificationManager.isNotificationPolicyAccessGranted) return false
        val filterBefore = interruptionFilter
        try {
            audioManager.ringerMode = when (mode) {
                RingerMode.SOUND -> AudioManager.RINGER_MODE_NORMAL
                RingerMode.SILENT -> AudioManager.RINGER_MODE_SILENT
            }
        } catch (error: SecurityException) {
            Logger.w("Ringer mode refused", error)
            return false
        }
        // In AOSP an app that chooses "silent" also turns Do Not Disturb on. To be
        // checked on HyperOS (ENGINEERING.md §1.B.3).
        Logger.d {
            "ringer mode $mode -> ${audioManager.ringerMode}, " +
                "dnd filter $filterBefore -> $interruptionFilter"
        }
        return true
    }

    override fun startListening(onChange: (AudioChange) -> Unit) {
        if (this.onChange != null) return
        this.onChange = onChange
        // Exported: the sender is the system, not this app.
        context.registerReceiver(
            volumeReceiver,
            IntentFilter(VOLUME_CHANGED_ACTION),
            Context.RECEIVER_EXPORTED,
        )
        context.registerReceiver(
            ringerReceiver,
            IntentFilter(AudioManager.RINGER_MODE_CHANGED_ACTION),
            Context.RECEIVER_EXPORTED,
        )
        audioManager.addOnModeChangedListener(context.mainExecutor, modeListener)
        lastReportedPlaying = null
        audioManager.registerAudioPlaybackCallback(playbackCallback, Handler(context.mainLooper))
        Logger.d { "audio listeners registered" }
    }

    override fun stopListening() {
        if (onChange == null) return
        onChange = null
        context.unregisterReceiver(volumeReceiver)
        context.unregisterReceiver(ringerReceiver)
        audioManager.removeOnModeChangedListener(modeListener)
        audioManager.unregisterAudioPlaybackCallback(playbackCallback)
    }

    private fun isMedia(config: AudioPlaybackConfiguration) =
        when (config.audioAttributes.usage) {
            AudioAttributes.USAGE_MEDIA,
            AudioAttributes.USAGE_GAME,
            // Players that declare nothing are treated as media by the system too.
            AudioAttributes.USAGE_UNKNOWN,
            -> true
            else -> false
        }

    private companion object {
        // Not in the public SDK (D-016): names copied from the AOSP AudioManager.
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        const val EXTRA_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
    }
}
