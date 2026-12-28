package io.github.davekingdoms.pixelcontrols.system

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.media.MediaRouter2
import android.provider.Settings
import io.github.davekingdoms.pixelcontrols.MainActivity
import io.github.davekingdoms.pixelcontrols.log.Logger

/** Opens the pages of the system settings, also from the service. */
object SystemIntents {
    fun openAccessibility(context: Context) =
        open(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)

    /** The list of the apps that may change Do Not Disturb and the ringer mode. */
    fun openDndAccess(context: Context) =
        open(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)

    /** The "Sounds" page of HyperOS (D-014). */
    fun openSoundSettings(context: Context) = open(context, Settings.ACTION_SOUND_SETTINGS)

    fun openApp(context: Context) = start(context, Intent(context, MainActivity::class.java))

    /** The system chooser of the audio output (S3). */
    fun openOutputSwitcher(context: Context) {
        val shown = MediaRouter2.getInstance(context).showSystemOutputSwitcher()
        if (!shown) Logger.w("The system has no output switcher")
    }

    private fun open(context: Context, action: String) = start(context, Intent(action))

    private fun start(context: Context, intent: Intent) {
        try {
            // A service has no task of its own to open the page in.
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (error: ActivityNotFoundException) {
            Logger.w("No settings page for $intent", error)
        }
    }
}
