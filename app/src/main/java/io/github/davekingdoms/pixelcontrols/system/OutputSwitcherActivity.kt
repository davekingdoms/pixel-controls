package io.github.davekingdoms.pixelcontrols.system

import android.app.Activity
import android.media.MediaRouter2
import io.github.davekingdoms.pixelcontrols.log.Logger

/**
 * Invisible step towards the system chooser of the audio output (S3). The system
 * ignores the request of an app that is not in the foreground, and neither the
 * service nor its overlays count: only an activity does.
 */
class OutputSwitcherActivity : Activity() {
    private var requested = false

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        // With the focus the app is surely in the foreground for the system.
        if (!hasFocus || requested) return
        requested = true
        val shown = MediaRouter2.getInstance(this).showSystemOutputSwitcher()
        Logger.i { "output switcher shown=$shown" }
        // The chooser belongs to the system and stays after this activity.
        finish()
    }
}
