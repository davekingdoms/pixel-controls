package io.github.davekingdoms.pixelcontrols.volume

import android.view.KeyEvent.ACTION_DOWN
import android.view.KeyEvent.ACTION_UP
import android.view.KeyEvent.KEYCODE_A
import android.view.KeyEvent.KEYCODE_VOLUME_DOWN
import android.view.KeyEvent.KEYCODE_VOLUME_UP
import io.github.davekingdoms.pixelcontrols.volume.VolumeDirection.LOWER
import io.github.davekingdoms.pixelcontrols.volume.VolumeDirection.RAISE
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class VolumeKeyHandlerTest {
    private var screenOn = true
    private val steps = mutableListOf<VolumeDirection>()

    private fun TestScope.handler() = VolumeKeyHandler(this, { screenOn }, { steps += it })

    private fun TestScope.advance(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun `a short press makes one step and consumes both events`() = runTest {
        val handler = handler()

        assertTrue(handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN))
        advance(100)
        assertTrue(handler.onKey(KEYCODE_VOLUME_UP, ACTION_UP))
        advanceUntilIdle()

        assertEquals(listOf(RAISE), steps)
    }

    @Test
    fun `other keys are left to the system`() = runTest {
        val handler = handler()

        assertFalse(handler.onKey(KEYCODE_A, ACTION_DOWN))
        assertFalse(handler.onKey(KEYCODE_A, ACTION_UP))
        assertTrue(steps.isEmpty())
    }

    @Test
    fun `with the screen off the press is left to the system, even if it turns on before the release`() =
        runTest {
            val handler = handler()
            screenOn = false
            assertFalse(handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN))

            screenOn = true
            assertFalse(handler.onKey(KEYCODE_VOLUME_UP, ACTION_UP))
            assertTrue(steps.isEmpty())
        }

    @Test
    fun `when the screen turns off during a press the repeat stops and the release is consumed`() =
        runTest {
            val handler = handler()
            handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN)

            screenOn = false
            advanceUntilIdle()

            assertEquals(listOf(RAISE), steps)
            assertTrue(handler.onKey(KEYCODE_VOLUME_UP, ACTION_UP))
        }

    @Test
    fun `holding a key repeats the step after the initial delay until the release`() = runTest {
        val handler = handler()

        handler.onKey(KEYCODE_VOLUME_DOWN, ACTION_DOWN)
        advance(VolumeKeyHandler.REPEAT_DELAY_MS - 1)
        assertEquals(1, steps.size)
        advance(1)
        assertEquals(2, steps.size)
        advance(2 * VolumeKeyHandler.REPEAT_INTERVAL_MS)
        assertEquals(4, steps.size)

        handler.onKey(KEYCODE_VOLUME_DOWN, ACTION_UP)
        advanceUntilIdle()
        assertEquals(List(4) { LOWER }, steps)
    }

    @Test
    fun `repeats sent by the system do not add steps`() = runTest {
        val handler = handler()

        handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN)
        assertTrue(handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN))
        assertEquals(1, steps.size)

        handler.onKey(KEYCODE_VOLUME_UP, ACTION_UP)
    }

    @Test
    fun `pressing the other key takes over the repeat`() = runTest {
        val handler = handler()

        handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN)
        handler.onKey(KEYCODE_VOLUME_DOWN, ACTION_DOWN)
        // Releasing the first key does not stop the second one.
        assertTrue(handler.onKey(KEYCODE_VOLUME_UP, ACTION_UP))
        advance(VolumeKeyHandler.REPEAT_DELAY_MS)
        assertEquals(listOf(RAISE, LOWER, LOWER), steps)

        assertTrue(handler.onKey(KEYCODE_VOLUME_DOWN, ACTION_UP))
        advanceUntilIdle()
        assertEquals(3, steps.size)
    }

    @Test
    fun `the repeat ends by itself when the release never arrives, and the next press works`() =
        runTest {
            val handler = handler()

            handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN)
            advanceUntilIdle()
            assertEquals(1 + VolumeKeyHandler.MAX_REPEATS, steps.size)

            steps.clear()
            handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN)
            assertEquals(listOf(RAISE), steps)
            handler.onKey(KEYCODE_VOLUME_UP, ACTION_UP)
        }

    @Test
    fun `stop ends the repeat`() = runTest {
        val handler = handler()

        handler.onKey(KEYCODE_VOLUME_UP, ACTION_DOWN)
        handler.stop()
        advanceUntilIdle()

        assertEquals(1, steps.size)
    }
}
