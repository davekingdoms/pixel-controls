package io.github.davekingdoms.pixelcontrols.volume

import android.media.AudioManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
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
    fun `media have a second slider only when the keys act on something else`() {
        assertNull(repository.state.value.secondaryStream)

        port.mode = AudioManager.MODE_IN_COMMUNICATION
        repository.adjustActiveStream(VolumeDirection.LOWER)
        assertEquals(VolumeStream.MEDIA, repository.state.value.secondaryStream)

        port.mode = AudioManager.MODE_NORMAL
        repository.adjustActiveStream(VolumeDirection.LOWER)
        assertNull(repository.state.value.secondaryStream)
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

        port.listener!!(AudioChange.Volume(VolumeStream.ALARM))

        assertEquals(12, volumeOf(VolumeStream.ALARM))
    }

    @Test
    fun `an audio mode change updates the active stream`() {
        repository.start()
        port.mode = AudioManager.MODE_IN_COMMUNICATION

        port.listener!!(AudioChange.AudioMode)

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

    @Test
    fun `a volume chosen on the slider reaches the system and the state`() {
        repository.setVolume(VolumeStream.MEDIA, 120)

        assertEquals(120, port.readStream(VolumeStream.MEDIA).volume)
        assertEquals(120, volumeOf(VolumeStream.MEDIA))
    }

    @Test
    fun `the ringtone follows the notifications`() {
        repository.setVolume(VolumeStream.NOTIFICATION, 12)

        assertEquals(12, volumeOf(VolumeStream.NOTIFICATION))
        assertEquals(12, volumeOf(VolumeStream.RING))
        assertEquals(50, volumeOf(VolumeStream.MEDIA))
    }

    @Test
    fun `raising the notifications ends the silent mode`() {
        repository.setRingerMode(RingerMode.SILENT)

        repository.setVolume(VolumeStream.NOTIFICATION, 0)
        assertEquals(RingerMode.SILENT, repository.state.value.ringerMode)

        repository.setVolume(VolumeStream.NOTIFICATION, 4)
        assertEquals(RingerMode.SOUND, repository.state.value.ringerMode)
        assertEquals(4, volumeOf(VolumeStream.RING))
    }

    @Test
    fun `a new output brings its own volumes`() {
        repository.start()
        val headphones = OutputDevice(OutputKind.BLUETOOTH, "Buds")
        port.output = headphones
        port.setVolume(VolumeStream.MEDIA, 30)

        port.listener!!(AudioChange.Output)

        assertEquals(headphones, repository.state.value.output)
        assertEquals(30, volumeOf(VolumeStream.MEDIA))
    }

    @Test
    fun `silent mode is published together with the streams it mutes`() {
        assertTrue(repository.setRingerMode(RingerMode.SILENT))

        val state = repository.state.value
        assertEquals(RingerMode.SILENT, state.ringerMode)
        assertTrue(state.streams.getValue(VolumeStream.RING).isSilent)
        assertFalse(state.streams.getValue(VolumeStream.MEDIA).isSilent)
    }

    @Test
    fun `without the policy access the ringer mode does not change`() {
        port.hasPolicyAccess = false

        assertFalse(repository.setRingerMode(RingerMode.SILENT))
        assertEquals(RingerMode.SOUND, repository.state.value.ringerMode)
    }

    @Test
    fun `ringer and playback changes made by others reach the state`() {
        repository.start()
        port.ringerMode = RingerMode.SILENT
        port.isPlaying = true

        port.listener!!(AudioChange.Playback)
        assertTrue(repository.state.value.isPlaying)
        assertEquals(RingerMode.SOUND, repository.state.value.ringerMode)

        port.listener!!(AudioChange.Ringer)
        assertEquals(RingerMode.SILENT, repository.state.value.ringerMode)
    }
}
