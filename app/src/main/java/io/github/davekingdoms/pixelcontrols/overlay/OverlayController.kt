package io.github.davekingdoms.pixelcontrols.overlay

import io.github.davekingdoms.pixelcontrols.log.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What is on screen. */
enum class OverlayState {
    HIDDEN,
    POPUP,

    /** The popup with the ringer selector open. */
    RINGER_SELECTOR,

    /** The full panel, without the popup (M6). */
    FULL_PANEL,
}

/**
 * Decides which panel is on screen and closes the popup after a while without
 * interaction (M5), counted from when the finger leaves it (D-023). The full panel stays until the user closes it. Main thread only.
 */
class OverlayController(
    private val scope: CoroutineScope,
    private val popup: OverlayWindow,
    private val fullPanel: OverlayWindow,
    /** Read at every interaction, so that a new setting applies at once. */
    private val autoDismissMs: () -> Long,
) {
    private val _state = MutableStateFlow(OverlayState.HIDDEN)
    val state: StateFlow<OverlayState> = _state.asStateFlow()

    private var dismissJob: Job? = null
    private var fingerDown = false

    /** @param requestedAt when the service received the key, in uptime ms. */
    fun onVolumeKey(requestedAt: Long) {
        if (_state.value == OverlayState.HIDDEN) {
            popup.show(requestedAt)
            moveTo(OverlayState.POPUP)
        }
        onInteraction()
    }

    /** Any use of the popup other than the keys: it stays open for the full time again. */
    fun onInteraction() {
        when (_state.value) {
            OverlayState.POPUP, OverlayState.RINGER_SELECTOR -> restartTimer()
            OverlayState.HIDDEN, OverlayState.FULL_PANEL -> Unit
        }
    }

    /** A finger went down on the popup: it must not close under it. */
    fun onTouchStart() {
        fingerDown = true
        dismissJob?.cancel()
    }

    fun onTouchEnd() {
        fingerDown = false
        onInteraction()
    }

    fun openRingerSelector() {
        if (_state.value != OverlayState.POPUP) return
        moveTo(OverlayState.RINGER_SELECTOR)
        restartTimer()
    }

    fun closeRingerSelector() {
        if (_state.value != OverlayState.RINGER_SELECTOR) return
        moveTo(OverlayState.POPUP)
        restartTimer()
    }

    /** Replaces the popup with the full panel. */
    fun openFullPanel(requestedAt: Long) {
        if (_state.value == OverlayState.FULL_PANEL) return
        dismiss()
        fullPanel.show(requestedAt)
        moveTo(OverlayState.FULL_PANEL)
    }

    /** Hides whatever is on screen: timeout, touch outside, service disconnected. */
    fun dismiss() {
        dismissJob?.cancel()
        dismissJob = null
        fingerDown = false
        when (_state.value) {
            OverlayState.HIDDEN -> return
            OverlayState.POPUP, OverlayState.RINGER_SELECTOR -> popup.hide()
            OverlayState.FULL_PANEL -> fullPanel.hide()
        }
        moveTo(OverlayState.HIDDEN)
    }

    private fun restartTimer() {
        dismissJob?.cancel()
        if (fingerDown) return
        dismissJob = scope.launch {
            delay(autoDismissMs())
            dismiss()
        }
    }

    private fun moveTo(next: OverlayState) {
        Logger.d { "overlay ${_state.value} -> $next" }
        _state.value = next
    }
}
