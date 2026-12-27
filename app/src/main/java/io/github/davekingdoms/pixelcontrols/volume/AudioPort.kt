package io.github.davekingdoms.pixelcontrols.volume

/** The few AudioManager calls the app needs, behind an interface so that tests can fake them. */
interface AudioPort {
    /** One of the `AudioManager.MODE_*` constants. */
    val mode: Int

    fun readStream(stream: VolumeStream): StreamState

    /** Moves the volume by one system step, without showing the system UI. */
    fun adjust(stream: VolumeStream, direction: VolumeDirection)

    /**
     * Calls [onChange] on the main thread when anything changes the volume of a
     * stream or the audio mode. The stream is null when the mode changed.
     */
    fun startListening(onChange: (VolumeStream?) -> Unit)

    fun stopListening()
}
