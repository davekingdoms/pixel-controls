package io.github.davekingdoms.pixelcontrols.overlay

/** What [OverlayController] needs from a window, so that tests can fake it. */
interface OverlayWindow {
    /**
     * Shows the window; does nothing if it is already visible.
     *
     * @param requestedAt when the service received the key, in uptime ms (DoD D5).
     */
    fun show(requestedAt: Long)

    /** The window may stay a little longer, without taking touches, while its content exits. */
    fun hide()
}
