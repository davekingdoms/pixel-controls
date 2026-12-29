package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.ui.unit.dp
import org.junit.Assert.assertEquals
import org.junit.Test

class PopupPositionTest {
    @Test
    fun `the middle leaves the same space above and below the closed popup`() {
        assertEquals(163f, popupBottom(700.dp, bias = 0.5f).value, 0.01f)
    }

    @Test
    fun `the ends keep the margin, also with the ringer selector open`() {
        assertEquals(8f, popupBottom(700.dp, bias = 1f).value, 0.01f)
        // 700 - 424 of popup with the selector - 8 of margin.
        assertEquals(268f, popupBottom(700.dp, bias = 0f).value, 0.01f)
    }

    @Test
    fun `a screen that is too low keeps the popup on the bottom`() {
        assertEquals(8f, popupBottom(380.dp, bias = 0f).value, 0.01f)
    }
}
