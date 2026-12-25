package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager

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

data class StreamState(
    val volume: Int,
    val min: Int,
    val max: Int,
    val muted: Boolean,
)

/** Snapshot of the system audio state. Only [AudioRepository] creates it. */
data class AudioState(
    val streams: Map<VolumeStream, StreamState>,
    /** The stream the volume keys act on. */
    val activeStream: VolumeStream,
)
