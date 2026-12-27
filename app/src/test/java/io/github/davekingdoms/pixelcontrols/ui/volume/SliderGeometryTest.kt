package io.github.davekingdoms.pixelcontrols.ui.volume

import org.junit.Assert.assertEquals
import org.junit.Test

class SliderGeometryTest {
    // The real measures in dp: 254 long, handle 4 with 6 of gap on each side.
    private val geometry = SliderGeometry(length = 254f, handleSpace = 16f)

    @Test
    fun `at the minimum there is no fill and the handle is at the bottom`() {
        assertEquals(238f, geometry.emptyEnd(0f), 0.01f)
        assertEquals(246f, geometry.handleCenter(0f), 0.01f)
        assertEquals(254f, geometry.fillStart(0f), 0.01f)
    }

    @Test
    fun `at the maximum there is no empty track`() {
        assertEquals(0f, geometry.emptyEnd(1f), 0.01f)
        assertEquals(8f, geometry.handleCenter(1f), 0.01f)
        assertEquals(16f, geometry.fillStart(1f), 0.01f)
    }

    @Test
    fun `a touch puts the handle under the finger`() {
        for (fraction in listOf(0f, 0.3f, 0.5f, 1f)) {
            assertEquals(fraction, geometry.fractionAt(geometry.handleCenter(fraction)), 0.001f)
        }
    }

    @Test
    fun `touches past the ends stay at the ends`() {
        assertEquals(1f, geometry.fractionAt(-40f), 0f)
        assertEquals(0f, geometry.fractionAt(400f), 0f)
    }
}
