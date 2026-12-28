package io.github.davekingdoms.pixelcontrols.volume

/** What changed outside the app. */
sealed interface AudioChange {
    data class Volume(val stream: VolumeStream) : AudioChange

    data object AudioMode : AudioChange

    data object Ringer : AudioChange

    data object Playback : AudioChange

    data object Output : AudioChange
}

/** The few AudioManager calls the app needs, behind an interface so that tests can fake them. */
interface AudioPort {
    /** One of the `AudioManager.MODE_*` constants. */
    val mode: Int

    val ringerMode: RingerMode

    /** True while any app plays media or game audio. */
    val isPlaying: Boolean

    val output: OutputDevice

    fun readStream(stream: VolumeStream): StreamState

    /** Moves the volume by one system step, without showing the system UI. */
    fun adjust(stream: VolumeStream, direction: VolumeDirection)

    /** Sets the volume in system steps, without showing the system UI. */
    fun setVolume(stream: VolumeStream, volume: Int)

    /** Returns false when the user has not granted Do Not Disturb access (case 6). */
    fun setRingerMode(mode: RingerMode): Boolean

    /** Calls [onChange] on the main thread when anything changes the audio state. */
    fun startListening(onChange: (AudioChange) -> Unit)

    fun stopListening()
}
