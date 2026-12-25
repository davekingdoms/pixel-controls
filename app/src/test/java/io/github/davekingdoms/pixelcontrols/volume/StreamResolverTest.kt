package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Test

class StreamResolverTest {
    @Test
    fun `calls use the call stream`() {
        assertEquals(VolumeStream.CALL, StreamResolver.resolve(AudioManager.MODE_IN_CALL))
        assertEquals(VolumeStream.CALL, StreamResolver.resolve(AudioManager.MODE_IN_COMMUNICATION))
    }

    @Test
    fun `everything else uses the media stream`() {
        assertEquals(VolumeStream.MEDIA, StreamResolver.resolve(AudioManager.MODE_NORMAL))
        assertEquals(VolumeStream.MEDIA, StreamResolver.resolve(AudioManager.MODE_RINGTONE))
    }
}
