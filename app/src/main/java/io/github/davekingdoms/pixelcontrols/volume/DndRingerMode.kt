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

    fun onChosen(mode: RingerMode, dndActive: Boolean) {
        chosen = if (dndActive) mode else null
    }

    /** A different mode in the settings means that the user chose again elsewhere. */
    fun onStoredChanged(stored: RingerMode) {
        if (stored != chosen) chosen = null
    }

    /** Returns the mode to apply again now that Do Not Disturb is off, if any. */
    fun onDndEnded(): RingerMode? = chosen.also { chosen = null }
}
