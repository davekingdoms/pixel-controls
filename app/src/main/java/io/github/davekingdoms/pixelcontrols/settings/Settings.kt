package io.github.davekingdoms.pixelcontrols.settings

/** User settings (S4). The defaults are the values approved in DESIGN.md. */
data class Settings(
    /** Time without interaction before the popup closes. */
    val autoDismissMs: Int = 3_000,
    /** Vertical position of the popup: 0 = top, 0.5 = center, 1 = bottom. */
    val popupVerticalBias: Float = 0.5f,
    /** "No restrictions" for the battery: no API tells it, the user ticks it. */
    val batteryDone: Boolean = false,
    /** HyperOS "Autostart": as above. */
    val autostartDone: Boolean = false,
)

/** The choices for [Settings.autoDismissMs]. */
val AutoDismissChoicesMs = listOf(3_000, 5_000, 10_000)
