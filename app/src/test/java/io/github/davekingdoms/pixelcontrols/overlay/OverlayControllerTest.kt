package io.github.davekingdoms.pixelcontrols.overlay

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class OverlayControllerTest {
    private class FakeWindow : OverlayWindow {
        val calls = mutableListOf<String>()

        override fun show(requestedAt: Long) {
            calls += "show $requestedAt"
        }

        override fun hide() {
            calls += "hide"
        }
    }

    private val popup = FakeWindow()
    private val fullPanel = FakeWindow()
    private var timeout = 3_000L

    private fun TestScope.controller() = OverlayController(this, popup, fullPanel) { timeout }

    private fun TestScope.advance(ms: Long) {
        advanceTimeBy(ms)
        runCurrent()
    }

    @Test
    fun `a key shows the popup, which closes after the timeout`() = runTest {
        val controller = controller()

        controller.onVolumeKey(requestedAt = 42)
        assertEquals(OverlayState.POPUP, controller.state.value)
        advance(2_999)
        assertEquals(listOf("show 42"), popup.calls)

        advance(1)
        assertEquals(listOf("show 42", "hide"), popup.calls)
        assertEquals(OverlayState.HIDDEN, controller.state.value)
    }

    @Test
    fun `every key restarts the timer without showing the popup again`() = runTest {
        val controller = controller()

        controller.onVolumeKey(requestedAt = 0)
        advance(2_000)
        controller.onVolumeKey(requestedAt = 2_000)
        advance(2_999)
        assertEquals(listOf("show 0"), popup.calls)

        advance(1)
        assertEquals(listOf("show 0", "hide"), popup.calls)
    }

    @Test
    fun `dismiss hides at once, and the old timer does not close the next popup`() = runTest {
        val controller = controller()

        controller.onVolumeKey(requestedAt = 0)
        advance(1_000)
        controller.dismiss()
        assertEquals(listOf("show 0", "hide"), popup.calls)

        controller.onVolumeKey(requestedAt = 1_000)
        advance(2_500)
        assertEquals(OverlayState.POPUP, controller.state.value)
        controller.dismiss()
    }

    @Test
    fun `dismiss does nothing when no panel is on screen`() = runTest {
        controller().dismiss()

        assertEquals(emptyList<String>(), popup.calls)
    }

    @Test
    fun `an interaction restarts the timer, but does not show a hidden popup`() = runTest {
        val controller = controller()
        controller.onInteraction()
        assertEquals(emptyList<String>(), popup.calls)

        controller.onVolumeKey(requestedAt = 0)
        advance(2_000)
        controller.onInteraction()
        advance(2_999)
        assertEquals(OverlayState.POPUP, controller.state.value)
        advance(1)
        assertEquals(OverlayState.HIDDEN, controller.state.value)
    }

    @Test
    fun `the ringer selector opens only from the popup and closes with it`() = runTest {
        val controller = controller()
        controller.openRingerSelector()
        assertEquals(OverlayState.HIDDEN, controller.state.value)

        controller.onVolumeKey(requestedAt = 0)
        controller.openRingerSelector()
        assertEquals(OverlayState.RINGER_SELECTOR, controller.state.value)

        controller.onVolumeKey(requestedAt = 0)
        assertEquals(OverlayState.RINGER_SELECTOR, controller.state.value)

        advance(3_000)
        assertEquals(OverlayState.HIDDEN, controller.state.value)
        assertEquals(listOf("show 0", "hide"), popup.calls)
    }

    @Test
    fun `the full panel replaces the popup and does not close by itself`() = runTest {
        val controller = controller()
        controller.onVolumeKey(requestedAt = 0)

        controller.openFullPanel(requestedAt = 1)
        assertEquals(listOf("show 0", "hide"), popup.calls)
        assertEquals(OverlayState.FULL_PANEL, controller.state.value)

        advance(60_000)
        assertEquals(listOf("show 1"), fullPanel.calls)

        controller.dismiss()
        assertEquals(listOf("show 1", "hide"), fullPanel.calls)
        assertEquals(OverlayState.HIDDEN, controller.state.value)
    }

    @Test
    fun `keys do not bring the popup over the full panel`() = runTest {
        val controller = controller()
        controller.openFullPanel(requestedAt = 0)

        controller.onVolumeKey(requestedAt = 1)
        advance(3_000)

        assertEquals(emptyList<String>(), popup.calls)
        assertEquals(OverlayState.FULL_PANEL, controller.state.value)
        controller.dismiss()
    }

    @Test
    fun `the popup stays while a finger is on it, then for the full time`() = runTest {
        val controller = controller()
        controller.onVolumeKey(requestedAt = 0)
        advance(2_000)

        controller.onTouchStart()
        controller.onInteraction()
        advance(60_000)
        assertEquals(OverlayState.POPUP, controller.state.value)

        controller.onTouchEnd()
        advance(2_999)
        assertEquals(OverlayState.POPUP, controller.state.value)
        advance(1)
        assertEquals(OverlayState.HIDDEN, controller.state.value)
    }

    @Test
    fun `a popup closed under a finger does not stop the timer of the next one`() = runTest {
        val controller = controller()
        controller.onVolumeKey(requestedAt = 0)
        controller.onTouchStart()
        controller.dismiss()

        controller.onVolumeKey(requestedAt = 1)
        advance(3_000)

        assertEquals(OverlayState.HIDDEN, controller.state.value)
    }

    @Test
    fun `a new timeout applies from the next key`() = runTest {
        val controller = controller()
        controller.onVolumeKey(requestedAt = 0)
        advanceUntilIdle()

        timeout = 10_000
        controller.onVolumeKey(requestedAt = 0)
        advance(9_999)
        assertEquals(OverlayState.POPUP, controller.state.value)
        advance(1)
        assertEquals(OverlayState.HIDDEN, controller.state.value)
    }
}
