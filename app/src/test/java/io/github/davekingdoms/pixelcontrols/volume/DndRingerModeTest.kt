package io.github.davekingdoms.pixelcontrols.volume

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DndRingerModeTest {
    private val ringer = DndRingerMode()

    private fun currentInDnd(stored: RingerMode) =
        ringer.current(dndActive = true, reported = RingerMode.SILENT, stored = stored)

    @Test
    fun `with Do Not Disturb on the stored mode wins over the reported one`() {
        assertEquals(RingerMode.SOUND, currentInDnd(stored = RingerMode.SOUND))
    }

    @Test
    fun `with Do Not Disturb off the reported mode wins, the stored one may be late`() {
        val current = ringer.current(
            dndActive = false,
            reported = RingerMode.SILENT,
            stored = RingerMode.SOUND,
        )

        assertEquals(RingerMode.SILENT, current)
    }

    @Test
    fun `a mode chosen in Do Not Disturb shows at once and is applied again at the end`() {
        ringer.onChosen(RingerMode.SILENT, dndActive = true)
        assertEquals(RingerMode.SILENT, currentInDnd(stored = RingerMode.SOUND))

        ringer.onStoredChanged(RingerMode.SILENT)
        assertEquals(RingerMode.SILENT, ringer.onDndEnded())
        assertNull(ringer.onDndEnded())
    }

    @Test
    fun `a later choice made elsewhere replaces ours`() {
        ringer.onChosen(RingerMode.SILENT, dndActive = true)

        ringer.onStoredChanged(RingerMode.SOUND)

        assertEquals(RingerMode.SOUND, currentInDnd(stored = RingerMode.SOUND))
        assertNull(ringer.onDndEnded())
    }

    @Test
    fun `a mode chosen with Do Not Disturb off is not applied again`() {
        ringer.onChosen(RingerMode.SILENT, dndActive = false)

        assertNull(ringer.onDndEnded())
    }
}
