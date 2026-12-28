package io.github.davekingdoms.pixelcontrols.volume

/**
 * The ringer mode to show and to restore around Do Not Disturb (B-003).
 *
 * While Do Not Disturb is on, Android reports "silent" to the apps whatever the
 * ringer mode is: the real one is only in the system settings, written with some
 * delay. When it goes off, the system restores the mode it had saved before, and
 * loses what an app chose in the meantime.
 */
class DndRingerMode {
    /** Chosen in the popup while Do Not Disturb was on, and not replaced since. */
    private var chosen: RingerMode? = null

    /**
     * @param reported the mode that Android tells the apps.
     * @param stored the mode in the system settings.
     */
    fun current(dndActive: Boolean, reported: RingerMode, stored: RingerMode): RingerMode =
        if (dndActive) chosen ?: stored else reported

    /**
     * What to ask Android, in order, to get [mode]. While Do Not Disturb is on the
     * reported mode is already "silent", and asking for it again changes nothing:
     * it takes a passage through "sound" (test D15). The system writes only the
     * last of the two modes in the settings.
     */
    fun requestsFor(mode: RingerMode, dndActive: Boolean, reported: RingerMode): List<RingerMode> =
        if (dndActive && mode == reported) {
            RingerMode.entries.filter { it != mode } + mode
        } else {
            listOf(mode)
        }

    fun onChosen(mode: RingerMode, dndActive: Boolean) {
        chosen = if (dndActive) mode else null
    }

    /** A different mode in the settings means that the user chose again elsewhere. */
    fun onStoredChanged(stored: RingerMode) {
        if (stored != chosen) chosen = null
    }

    /**
     * The mode to apply again now that Do Not Disturb is off, or null. Until the
     * system has restored its own mode there is nothing to do yet: call it again
     * at the next change.
     */
    fun toRestore(reported: RingerMode): RingerMode? = chosen?.takeIf { it != reported }
}
