package io.github.davekingdoms.pixelcontrols.service

/** What the configuration app says about the service (ENGINEERING.md §1.B.4). */
enum class ServiceStatus {
    /** Turned on and connected: the volume keys open the popup. */
    ACTIVE,

    /** Turned on, waiting for the system to connect it. */
    STARTING,

    /**
     * Turned on, but the system gave up: after "Clear all" without Autostart it
     * never connects again until it is turned off and on (B-002).
     */
    STUCK,

    DISABLED,
    ;

    companion object {
        /** HyperOS connects the service again within about 30 s, when it does. */
        const val STARTING_TIMEOUT_MS = 40_000L

        /** @param waitedEnough [STARTING_TIMEOUT_MS] passed without a connection. */
        fun of(enabled: Boolean, connected: Boolean, waitedEnough: Boolean) = when {
            connected -> ACTIVE
            !enabled -> DISABLED
            waitedEnough -> STUCK
            else -> STARTING
        }
    }
}
