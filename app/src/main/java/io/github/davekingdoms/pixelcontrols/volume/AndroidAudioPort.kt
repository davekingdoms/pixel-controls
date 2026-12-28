package io.github.davekingdoms.pixelcontrols.volume

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.database.ContentObserver
import android.media.AudioAttributes
import android.media.AudioDeviceCallback
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.AudioPlaybackConfiguration
import android.os.Build
import android.os.Handler
import android.provider.Settings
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
            Logger.d { "ringer broadcast: ${describeRinger()}" }
            // When Do Not Disturb goes off this arrives about 0.5 s before the
            // broadcast about Do Not Disturb itself, with the restored mode.
            if (!isDndActive) restoreChosenMode()
            onChange?.invoke(AudioChange.Ringer)
        }
    }

    private val dndReceiver = object : BroadcastReceiver() {
        override fun onReceive(context: Context, intent: Intent) {
            Logger.d { "dnd broadcast: ${describeRinger()}" }
            if (!isDndActive) {
                restoreChosenMode()
                dndRingerMode.onChosen(reportedRingerMode, dndActive = false)
            }
            onChange?.invoke(AudioChange.Ringer)
        }
    }

    private val storedRingerObserver = object : ContentObserver(Handler(context.mainLooper)) {
        override fun onChange(selfChange: Boolean) {
            Logger.d { "stored ringer: ${describeRinger()}" }
            // Once Do Not Disturb is off the system writes the mode it restores,
            // which is not a choice of the user.
            if (isDndActive) dndRingerMode.onStoredChanged(storedRingerMode)
            onChange?.invoke(AudioChange.Ringer)
        }
    }
    private val dndRingerMode = DndRingerMode()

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

    private val deviceCallback = object : AudioDeviceCallback() {
        override fun onAudioDevicesAdded(added: Array<AudioDeviceInfo>) = onDevicesChanged()

        override fun onAudioDevicesRemoved(removed: Array<AudioDeviceInfo>) = onDevicesChanged()

        private fun onDevicesChanged() {
            onChange?.invoke(AudioChange.Output)
        }
    }

    private val interruptionFilter: Int
        get() = notificationManager.currentInterruptionFilter

    private val isDndActive: Boolean
        get() = when (interruptionFilter) {
            NotificationManager.INTERRUPTION_FILTER_PRIORITY,
            NotificationManager.INTERRUPTION_FILTER_ALARMS,
            NotificationManager.INTERRUPTION_FILTER_NONE,
            -> true
            else -> false
        }

    private val reportedRingerMode: RingerMode
        get() = ringerModeOf(audioManager.ringerMode)

    private val storedRingerMode: RingerMode
        get() = ringerModeOf(
            Settings.Global.getInt(
                context.contentResolver,
                Settings.Global.MODE_RINGER,
                AudioManager.RINGER_MODE_NORMAL,
            ),
        )

    override val mode: Int
        get() = audioManager.mode

    override val ringerMode: RingerMode
        get() = dndRingerMode.current(isDndActive, reportedRingerMode, storedRingerMode)

    // Without a privileged permission the system lists only the active players.
    override val isPlaying: Boolean
        get() = audioManager.activePlaybackConfigurations.any(::isMedia)

    override val output: OutputDevice
        get() {
            val device = audioManager.getAudioDevicesForAttributes(MediaAttributes).firstOrNull()
            return when (device?.type) {
                null,
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER,
                AudioDeviceInfo.TYPE_BUILTIN_SPEAKER_SAFE,
                AudioDeviceInfo.TYPE_BUILTIN_EARPIECE,
                -> OutputDevice(OutputKind.TABLET, name = null)
                AudioDeviceInfo.TYPE_BLUETOOTH_A2DP,
                AudioDeviceInfo.TYPE_BLUETOOTH_SCO,
                AudioDeviceInfo.TYPE_BLE_HEADSET,
                AudioDeviceInfo.TYPE_BLE_SPEAKER,
                AudioDeviceInfo.TYPE_BLE_BROADCAST,
                AudioDeviceInfo.TYPE_HEARING_AID,
                -> OutputDevice(OutputKind.BLUETOOTH, device.externalName)
                else -> OutputDevice(OutputKind.WIRED, device.externalName)
            }
        }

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
        val before = describeRinger()
        try {
            dndRingerMode.requestsFor(mode, isDndActive, reportedRingerMode).forEach { request ->
                audioManager.ringerMode = when (request) {
                    RingerMode.SOUND -> AudioManager.RINGER_MODE_NORMAL
                    RingerMode.SILENT -> AudioManager.RINGER_MODE_SILENT
                }
            }
        } catch (error: SecurityException) {
            Logger.w("Ringer mode refused", error)
            return false
        }
        dndRingerMode.onChosen(mode, isDndActive)
        // In AOSP an app that chooses "silent" also turns Do Not Disturb on. HyperOS
        // does not (test D5): the log would show it if an update changed that.
        Logger.d { "ringer mode $mode: $before -> ${describeRinger()}" }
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
        context.registerReceiver(
            dndReceiver,
            IntentFilter(NotificationManager.ACTION_INTERRUPTION_FILTER_CHANGED),
            Context.RECEIVER_EXPORTED,
        )
        context.contentResolver.registerContentObserver(
            Settings.Global.getUriFor(Settings.Global.MODE_RINGER),
            false,
            storedRingerObserver,
        )
        audioManager.addOnModeChangedListener(context.mainExecutor, modeListener)
        lastReportedPlaying = null
        audioManager.registerAudioPlaybackCallback(playbackCallback, Handler(context.mainLooper))
        audioManager.registerAudioDeviceCallback(deviceCallback, Handler(context.mainLooper))
        Logger.d { "audio listeners registered" }
    }

    override fun stopListening() {
        if (onChange == null) return
        onChange = null
        context.unregisterReceiver(volumeReceiver)
        context.unregisterReceiver(ringerReceiver)
        context.unregisterReceiver(dndReceiver)
        context.contentResolver.unregisterContentObserver(storedRingerObserver)
        audioManager.removeOnModeChangedListener(modeListener)
        audioManager.unregisterAudioPlaybackCallback(playbackCallback)
        audioManager.unregisterAudioDeviceCallback(deviceCallback)
    }

    private fun ringerModeOf(androidMode: Int) = when (androidMode) {
        AudioManager.RINGER_MODE_NORMAL -> RingerMode.SOUND
        else -> RingerMode.SILENT
    }

    private fun restoreChosenMode() {
        dndRingerMode.toRestore(reportedRingerMode)?.let(::setRingerMode)
    }

    private fun describeRinger() =
        "[reported=$reportedRingerMode stored=$storedRingerMode dnd filter=$interruptionFilter]"

    private fun isMedia(config: AudioPlaybackConfiguration) =
        when (config.audioAttributes.usage) {
            AudioAttributes.USAGE_MEDIA,
            AudioAttributes.USAGE_GAME,
            // Players that declare nothing are treated as media by the system too.
            AudioAttributes.USAGE_UNKNOWN,
            -> true
            else -> false
        }

    /** Android gives the name of the tablet to the devices that have none. */
    private val AudioDeviceInfo.externalName: String?
        get() = productName?.toString()?.takeIf { it.isNotBlank() && it != Build.MODEL }

    private companion object {
        val MediaAttributes: AudioAttributes =
            AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_MEDIA).build()

        // Not in the public SDK (D-016): names copied from the AOSP AudioManager.
        const val VOLUME_CHANGED_ACTION = "android.media.VOLUME_CHANGED_ACTION"
        const val EXTRA_STREAM_TYPE = "android.media.EXTRA_VOLUME_STREAM_TYPE"
    }
}
