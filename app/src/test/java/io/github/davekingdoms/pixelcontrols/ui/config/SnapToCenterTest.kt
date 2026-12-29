package io.github.davekingdoms.pixelcontrols.ui.config

import org.junit.Assert.assertEquals
import org.junit.Test

class SnapToCenterTest {
    @Test
    fun `near the center the slider goes to the center`() {
        assertEquals(0.5f, snapToCenter(0.48f), 0f)
        assertEquals(0.5f, snapToCenter(0.52f), 0f)
    }

    @Test
    fun `elsewhere it follows the finger`() {
        assertEquals(0.4f, snapToCenter(0.4f), 0f)
        assertEquals(0f, snapToCenter(0f), 0f)
        assertEquals(1f, snapToCenter(1f), 0f)
    }
}
