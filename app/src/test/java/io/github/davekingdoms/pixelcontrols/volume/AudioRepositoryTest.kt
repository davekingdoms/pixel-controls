package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class AudioRepositoryTest {
    private val port = FakeAudioPort()
    private val repository = AudioRepository(port)

    private fun volumeOf(stream: VolumeStream) =
        repository.state.value.streams.getValue(stream).volume

    @Test
    fun `a step changes the media volume and publishes the value read back`() {
        repository.adjustActiveStream(VolumeDirection.RAISE)

        assertEquals(60, port.readStream(VolumeStream.MEDIA).volume)
        assertEquals(60, volumeOf(VolumeStream.MEDIA))
    }

    @Test
    fun `during a call a step changes only the call volume`() {
        port.mode = AudioManager.MODE_IN_COMMUNICATION

        repository.adjustActiveStream(VolumeDirection.LOWER)

        assertEquals(4, volumeOf(VolumeStream.CALL))
        assertEquals(50, volumeOf(VolumeStream.MEDIA))
        assertEquals(VolumeStream.CALL, repository.state.value.activeStream)
    }

    @Test
    fun `a step at the maximum leaves the volume there`() {
        port.setVolume(VolumeStream.MEDIA, 160)

        repository.adjustActiveStream(VolumeDirection.RAISE)

        assertEquals(160, volumeOf(VolumeStream.MEDIA))
    }

    @Test
    fun `external volume changes reach the state`() {
        repository.start()
        port.setVolume(VolumeStream.ALARM, 12)

        port.listener!!(VolumeStream.ALARM)

        assertEquals(12, volumeOf(VolumeStream.ALARM))
    }

    @Test
    fun `an audio mode change updates the active stream`() {
        repository.start()
        port.mode = AudioManager.MODE_IN_COMMUNICATION

        port.listener!!(null)

        assertEquals(VolumeStream.CALL, repository.state.value.activeStream)
    }

    @Test
    fun `start reads the changes missed while stopped, stop removes the listener`() {
        port.setVolume(VolumeStream.MEDIA, 90)

        repository.start()
        assertEquals(90, volumeOf(VolumeStream.MEDIA))

        repository.stop()
        assertNull(port.listener)
    }
}
