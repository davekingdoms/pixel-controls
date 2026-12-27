package io.github.davekingdoms.pixelcontrols.overlay

import io.github.davekingdoms.pixelcontrols.log.Logger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** What is on screen. The ringer selector and the full panel come with 1.D.4 and 1.D.5. */
enum class OverlayState { HIDDEN, POPUP }

/**
 * Decides which panel is on screen and closes the popup after a while without
 * interaction (M5). Main thread only.
 */
class OverlayController(
    private val scope: CoroutineScope,
    private val popup: OverlayWindow,
    /** Read at every interaction, so that a new setting applies at once. */
    private val autoDismissMs: () -> Long,
) {
    private val _state = MutableStateFlow(OverlayState.HIDDEN)
    val state: StateFlow<OverlayState> = _state.asStateFlow()

    private var dismissJob: Job? = null

    /** @param requestedAt when the service received the key, in uptime ms. */
    fun onVolumeKey(requestedAt: Long) {
        if (_state.value == OverlayState.HIDDEN) {
            popup.show(requestedAt)
            moveTo(OverlayState.POPUP)
        }
        restartTimer()
    }

    /** Hides whatever is on screen: timeout, touch outside, service disconnected. */
    fun dismiss() {
        dismissJob?.cancel()
        dismissJob = null
        if (_state.value == OverlayState.HIDDEN) return
        popup.hide()
        moveTo(OverlayState.HIDDEN)
    }

    private fun restartTimer() {
        dismissJob?.cancel()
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
