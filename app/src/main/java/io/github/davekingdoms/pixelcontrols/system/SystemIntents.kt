package io.github.davekingdoms.pixelcontrols.system

import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.provider.Settings
import io.github.davekingdoms.pixelcontrols.log.Logger

/** Opens the pages of the system settings, also from the service. */
object SystemIntents {
    fun openAccessibility(context: Context) =
        open(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)

    /** The list of the apps that may change Do Not Disturb and the ringer mode. */
    fun openDndAccess(context: Context) =
        open(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)

    private fun open(context: Context, action: String) {
        try {
            // A service has no task of its own to open the page in.
            context.startActivity(Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
        } catch (error: ActivityNotFoundException) {
            Logger.w("No settings page for $action", error)
        }
    }
}
