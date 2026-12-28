package io.github.davekingdoms.pixelcontrols.overlay

import io.github.davekingdoms.pixelcontrols.volume.AudioRepository
import io.github.davekingdoms.pixelcontrols.volume.FakeAudioPort
import io.github.davekingdoms.pixelcontrols.volume.RingerMode
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class RingerSelectorTest {
    private object NoWindow : OverlayWindow {
        override fun show(requestedAt: Long) = Unit

        override fun hide() = Unit
    }

    private val port = FakeAudioPort()
    private var now = 1_000L
    private var accessRequests = 0

    private fun TestScope.withPopup(
        block: (selector: RingerSelector, overlay: OverlayController) -> Unit,
    ) {
        val overlay = OverlayController(this, NoWindow, NoWindow) { 3_000L }
        val selector = RingerSelector(
            audio = AudioRepository(port),
            overlay = overlay,
            uptimeMs = { now },
            onAccessMissing = { accessRequests++ },
        )
        overlay.onVolumeKey(requestedAt = 0)
        block(selector, overlay)
        overlay.dismiss()
    }

    @Test
    fun `the first tap opens the selector, the second one sets the mode and closes it`() = runTest {
        withPopup { selector, overlay ->
            selector.onTap(RingerMode.SOUND)
            assertEquals(OverlayState.RINGER_SELECTOR, overlay.state.value)
            assertEquals(RingerMode.SOUND, port.ringerMode)

            now += 400
            selector.onTap(RingerMode.SILENT)
            assertEquals(OverlayState.POPUP, overlay.state.value)
            assertEquals(RingerMode.SILENT, port.ringerMode)
        }
    }

    @Test
    fun `taps during the transition are ignored`() = runTest {
        withPopup { selector, overlay ->
            selector.onTap(RingerMode.SOUND)
            now += 399
            selector.onTap(RingerMode.SILENT)

            assertEquals(OverlayState.RINGER_SELECTOR, overlay.state.value)
            assertEquals(RingerMode.SOUND, port.ringerMode)
        }
    }

    @Test
    fun `without the access the mode stays and the access is requested`() = runTest {
        port.hasPolicyAccess = false
        withPopup { selector, _ ->
            selector.onTap(RingerMode.SOUND)
            now += 400
            selector.onTap(RingerMode.SILENT)

            assertEquals(RingerMode.SOUND, port.ringerMode)
            assertEquals(1, accessRequests)
        }
    }

    @Test
    fun `choosing the current mode only closes the selector`() = runTest {
        port.hasPolicyAccess = false
        withPopup { selector, overlay ->
            selector.onTap(RingerMode.SOUND)
            now += 400
            selector.onTap(RingerMode.SOUND)

            assertEquals(OverlayState.POPUP, overlay.state.value)
            assertEquals(0, accessRequests)
        }
    }
}
