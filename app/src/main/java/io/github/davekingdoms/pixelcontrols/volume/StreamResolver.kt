package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager

/** Chooses the stream the volume keys act on (M2). */
object StreamResolver {
    fun resolve(audioMode: Int): VolumeStream = when (audioMode) {
        AudioManager.MODE_IN_CALL, AudioManager.MODE_IN_COMMUNICATION -> VolumeStream.CALL
        else -> VolumeStream.MEDIA
    }
}
