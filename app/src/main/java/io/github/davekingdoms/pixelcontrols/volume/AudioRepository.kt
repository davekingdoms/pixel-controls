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

    private fun onExternalChange(stream: VolumeStream?) {
        // The broadcast arrives about 0.5 s late (spike 1.B.2): its value may be
        // stale already, so read the current one instead of trusting the extras.
        _state.update { current ->
            current.copy(
                streams = if (stream == null) {
                    current.streams
                } else {
                    current.streams + (stream to port.readStream(stream))
                },
                activeStream = StreamResolver.resolve(port.mode),
            )
        }
        Logger.d {
            val state = _state.value
            "external change: ${stream ?: "mode"}, active=${state.activeStream}, " +
                "volume=${stream?.let { state.streams[it]?.volume }}"
        }
    }

    private fun readAll() = AudioState(
        streams = VolumeStream.entries.associateWith(port::readStream),
        activeStream = StreamResolver.resolve(port.mode),
    )
}
