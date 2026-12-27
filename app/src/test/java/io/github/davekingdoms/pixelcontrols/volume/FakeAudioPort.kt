package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager

/** In-memory audio system with the ranges measured on the tablet (spike 1.B.2). */
class FakeAudioPort : AudioPort {
    override var mode = AudioManager.MODE_NORMAL

    val volumes = mutableMapOf(
        VolumeStream.MEDIA to StreamState(volume = 50, min = 0, max = 160, muted = false),
        VolumeStream.CALL to StreamState(volume = 5, min = 1, max = 11, muted = false),
        VolumeStream.RING to StreamState(volume = 8, min = 0, max = 16, muted = false),
        VolumeStream.NOTIFICATION to StreamState(volume = 8, min = 0, max = 16, muted = false),
        VolumeStream.ALARM to StreamState(volume = 7, min = 1, max = 15, muted = false),
    )

    var listener: ((VolumeStream?) -> Unit)? = null
        private set

    override fun readStream(stream: VolumeStream) = volumes.getValue(stream)

    override fun adjust(stream: VolumeStream, direction: VolumeDirection) {
        val step = if (stream == VolumeStream.MEDIA) 10 else 1
        val delta = if (direction == VolumeDirection.RAISE) step else -step
        val current = volumes.getValue(stream)
        setVolume(stream, (current.volume + delta).coerceIn(current.min, current.max))
    }

    fun setVolume(stream: VolumeStream, volume: Int) {
        volumes[stream] = volumes.getValue(stream).copy(volume = volume)
    }

    override fun startListening(onChange: (VolumeStream?) -> Unit) {
        listener = onChange
    }

    override fun stopListening() {
        listener = null
    }
}
