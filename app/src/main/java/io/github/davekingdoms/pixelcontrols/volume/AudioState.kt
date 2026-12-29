package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager
import kotlin.math.roundToInt

/** The streams the panel can show. The assistant stream is out of scope (BRAINSTORM.md). */
enum class VolumeStream(val androidType: Int) {
    MEDIA(AudioManager.STREAM_MUSIC),
    CALL(AudioManager.STREAM_VOICE_CALL),
    RING(AudioManager.STREAM_RING),
    NOTIFICATION(AudioManager.STREAM_NOTIFICATION),
    ALARM(AudioManager.STREAM_ALARM),
    ;

    companion object {
        /** Null for the stream types the panel does not show (system, accessibility, ...). */
        fun fromAndroidType(type: Int): VolumeStream? = entries.find { it.androidType == type }
    }
}

enum class VolumeDirection { RAISE, LOWER }

/** Vibration is out of scope: the tablet has no vibration motor (M4). */
enum class RingerMode { SOUND, SILENT }

data class StreamState(
    val volume: Int,
    val min: Int,
    val max: Int,
    val muted: Boolean,
) {
    /** True when nothing is heard. Calls and alarms never get here: their minimum is 1. */
    val isSilent: Boolean
        get() = muted || volume == 0

    /**
     * Position of the slider, from 0 to 1. Zero is silence: a stream that is still
     * heard at its minimum stops before the end of the track.
     */
    val fraction: Float
        get() = if (muted) 0f else fractionOf(volume)

    /** The lowest position a finger can reach. */
    val minFraction: Float
        get() = fractionOf(min)

    /** The system volume closest to a slider position. */
    fun volumeAt(fraction: Float): Int =
        (fraction.coerceIn(0f, 1f) * max).roundToInt().coerceIn(min, max)

    private fun fractionOf(volume: Int): Float =
        if (max <= 0) 0f else (volume.toFloat() / max).coerceIn(0f, 1f)
}

enum class OutputKind { TABLET, WIRED, BLUETOOTH }

/** Where the media are played. */
data class OutputDevice(
    val kind: OutputKind,
    /** Name of an external device, or null when Android does not tell it. */
    val name: String?,
)

/** Snapshot of the system audio state. Only [AudioRepository] creates it. */
data class AudioState(
    val streams: Map<VolumeStream, StreamState>,
    /** The stream the volume keys act on. */
    val activeStream: VolumeStream,
    val ringerMode: RingerMode,
    /** True while an app plays media: the popup shows the waveform (M7). */
    val isPlaying: Boolean,
    val output: OutputDevice,
) {
    /**
     * The stream of the second pill of the popup, or null without one (S1). As in
     * Android, media are always there when the keys act on something else.
     */
    val secondaryStream: VolumeStream?
        get() = VolumeStream.MEDIA.takeIf { activeStream != it }
}
