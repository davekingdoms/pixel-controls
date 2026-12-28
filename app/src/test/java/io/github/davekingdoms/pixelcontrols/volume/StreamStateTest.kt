package io.github.davekingdoms.pixelcontrols.volume

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class StreamStateTest {
    private val media = StreamState(volume = 40, min = 0, max = 160, muted = false)
    private val call = StreamState(volume = 1, min = 1, max = 11, muted = false)

    @Test
    fun `the fraction goes from silence to the maximum of the stream`() {
        assertEquals(0.25f, media.fraction, 0f)
        assertEquals(0f, media.copy(volume = 0).fraction, 0f)
        assertEquals(1f, call.copy(volume = 11).fraction, 0f)
    }

    @Test
    fun `a slider position becomes the closest system step`() {
        assertEquals(80, media.volumeAt(0.5f))
        assertEquals(6, call.volumeAt(0.5f))
        assertEquals(2, call.volumeAt(0.15f))
        assertEquals(1, call.volumeAt(0.12f))
    }

    @Test
    fun `a stream that cannot be silenced never reaches zero`() {
        assertEquals(1f / 11, call.fraction, 0.001f)
        assertEquals(1f / 11, call.minFraction, 0.001f)
        assertEquals(1, call.volumeAt(0f))
        assertEquals(0f, media.minFraction, 0f)
    }

    @Test
    fun `positions outside the track stay in the range`() {
        assertEquals(0, media.volumeAt(-0.3f))
        assertEquals(160, media.volumeAt(1.2f))
    }

    @Test
    fun `a muted stream shows zero and counts as silent`() {
        val muted = media.copy(muted = true)

        assertEquals(0f, muted.fraction, 0f)
        assertTrue(muted.isSilent)
    }

    @Test
    fun `the minimum of a call is not silent`() {
        assertFalse(call.isSilent)
        assertTrue(media.copy(volume = 0).isSilent)
    }
}
