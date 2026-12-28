package io.github.davekingdoms.pixelcontrols.volume

import io.github.davekingdoms.pixelcontrols.log.Logger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Single source of truth for the audio state (D-016). Every change goes to the
 * system first, then the real value is read back: the state never holds a guess.
 */
class AudioRepository(private val port: AudioPort) {
    private val _state = MutableStateFlow(readAll())
    val state: StateFlow<AudioState> = _state.asStateFlow()

    /** Follows the changes made by other apps, headsets and HyperOS until [stop]. */
    fun start() {
        refresh()
        port.startListening(::onExternalChange)
    }

    fun stop() = port.stopListening()

    fun refresh() {
        _state.value = readAll()
    }

    /** Moves the stream the keys act on by one step and returns it. */
    fun adjustActiveStream(direction: VolumeDirection): VolumeStream {
        val stream = StreamResolver.resolve(port.mode)
        val before = port.readStream(stream)
        port.adjust(stream, direction)
        val after = port.readStream(stream)
        _state.update {
            it.copy(streams = it.streams + (stream to after), activeStream = stream)
        }
        Logger.d { "adjust $stream $direction ${before.volume} -> ${after.volume}" }
        return stream
    }

    /**
     * Moves a stream to a volume chosen on its slider. The panel has a single row
     * for notifications and ringtone (M6): the ringtone follows it, and raising it
     * ends the silent mode, which would keep both at zero.
     */
    fun setVolume(stream: VolumeStream, volume: Int) {
        val fraction = port.readStream(stream).copy(volume = volume, muted = false).fraction
        if (stream == VolumeStream.NOTIFICATION && volume > 0 &&
            state.value.ringerMode == RingerMode.SILENT
        ) {
            setRingerMode(RingerMode.SOUND)
        }
        port.setVolume(stream, volume)
        val changed = mutableListOf(stream)
        if (stream == VolumeStream.NOTIFICATION) {
            val ring = port.readStream(VolumeStream.RING)
            // Nothing to do where the system already moves the two together.
            if (ring.muted || ring.volume != ring.volumeAt(fraction)) {
                port.setVolume(VolumeStream.RING, ring.volumeAt(fraction))
            }
            changed += VolumeStream.RING
        }
        val after = changed.associateWith(port::readStream)
        _state.update { it.copy(streams = it.streams + after) }
        Logger.d { "set $stream $volume -> ${after.mapValues { it.value.volume }}" }
    }

    /** Returns false, changing nothing, when Do Not Disturb access is missing. */
    fun setRingerMode(mode: RingerMode): Boolean {
        val changed = port.setRingerMode(mode)
        // The ringer mode also mutes or restores the ring and notification streams.
        if (changed) refresh()
        return changed
    }

    private fun onExternalChange(change: AudioChange) {
        // The broadcast arrives about 0.5 s late (spike 1.B.2): its value may be
        // stale already, so read the current one instead of trusting the extras.
        when (change) {
            is AudioChange.Volume -> _state.update {
                it.copy(
                    streams = it.streams + (change.stream to port.readStream(change.stream)),
                    activeStream = StreamResolver.resolve(port.mode),
                )
            }
            AudioChange.AudioMode -> _state.update {
                it.copy(activeStream = StreamResolver.resolve(port.mode))
            }
            AudioChange.Ringer -> refresh()
            AudioChange.Playback -> _state.update { it.copy(isPlaying = port.isPlaying) }
            AudioChange.Output -> refresh() // Each output has its own volumes.
        }
        Logger.d {
            val state = _state.value
            val volume = (change as? AudioChange.Volume)?.let { state.streams[it.stream]?.volume }
            "external change: $change, volume=$volume, active=${state.activeStream}, " +
                "ringer=${state.ringerMode}, playing=${state.isPlaying}"
        }
    }

    private fun readAll() = AudioState(
        streams = VolumeStream.entries.associateWith(port::readStream),
        activeStream = StreamResolver.resolve(port.mode),
        ringerMode = port.ringerMode,
        isPlaying = port.isPlaying,
        output = port.output,
    )
}
