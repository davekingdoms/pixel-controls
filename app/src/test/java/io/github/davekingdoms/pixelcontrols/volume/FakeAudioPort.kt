package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager

/** In-memory audio system with the ranges measured on the tablet (spike 1.B.2). */
class FakeAudioPort : AudioPort {
    override var mode = AudioManager.MODE_NORMAL
    override var ringerMode = RingerMode.SOUND
    override var isPlaying = false
    override var output = OutputDevice(OutputKind.TABLET, name = null)
    var hasPolicyAccess = true

    val volumes = mutableMapOf(
        VolumeStream.MEDIA to StreamState(volume = 50, min = 0, max = 160, muted = false),
        VolumeStream.CALL to StreamState(volume = 5, min = 1, max = 11, muted = false),
        VolumeStream.RING to StreamState(volume = 8, min = 0, max = 16, muted = false),
        VolumeStream.NOTIFICATION to StreamState(volume = 8, min = 0, max = 16, muted = false),
        VolumeStream.ALARM to StreamState(volume = 7, min = 1, max = 15, muted = false),
    )

    var listener: ((AudioChange) -> Unit)? = null
        private set

    override fun readStream(stream: VolumeStream) = volumes.getValue(stream)

    override fun adjust(stream: VolumeStream, direction: VolumeDirection) {
        val step = if (stream == VolumeStream.MEDIA) 10 else 1
        val delta = if (direction == VolumeDirection.RAISE) step else -step
        val current = volumes.getValue(stream)
        setVolume(stream, (current.volume + delta).coerceIn(current.min, current.max))
    }

    override fun setVolume(stream: VolumeStream, volume: Int) {
        volumes[stream] = volumes.getValue(stream).copy(volume = volume)
    }

    override fun setRingerMode(mode: RingerMode): Boolean {
        if (!hasPolicyAccess) return false
        ringerMode = mode
        for (stream in listOf(VolumeStream.RING, VolumeStream.NOTIFICATION)) {
            volumes[stream] = volumes.getValue(stream).copy(muted = mode == RingerMode.SILENT)
        }
        return true
    }

    override fun startListening(onChange: (AudioChange) -> Unit) {
        listener = onChange
    }

    override fun stopListening() {
        listener = null
    }
}
