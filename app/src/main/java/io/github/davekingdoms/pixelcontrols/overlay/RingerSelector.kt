package io.github.davekingdoms.pixelcontrols.overlay

import io.github.davekingdoms.pixelcontrols.volume.AudioRepository
import io.github.davekingdoms.pixelcontrols.volume.RingerMode

/**
 * The taps on the ringer selector (M4): the first one opens it, the second one
 * chooses the mode and closes it. Main thread only.
 */
class RingerSelector(
    private val audio: AudioRepository,
    private val overlay: OverlayController,
    private val uptimeMs: () -> Long,
    /** The user must grant Do Not Disturb access first (case 6). */
    private val onAccessMissing: () -> Unit,
) {
    private var lastTapAt: Long? = null

    /** @param mode the mode of the tapped button. */
    fun onTap(mode: RingerMode) {
        overlay.onInteraction()
        val now = uptimeMs()
        // The buttons are still moving: the tap may be meant for another one.
        if (lastTapAt?.let { now - it < TRANSITION_MS } == true) return
        lastTapAt = now

        if (overlay.state.value == OverlayState.POPUP) {
            overlay.openRingerSelector()
            return
        }
        overlay.closeRingerSelector()
        if (mode != audio.state.value.ringerMode && !audio.setRingerMode(mode)) onAccessMissing()
    }

    companion object {
        /** Duration of the opening and closing animations (DESIGN.md §1.C.3). */
        const val TRANSITION_MS = 400
    }
}
