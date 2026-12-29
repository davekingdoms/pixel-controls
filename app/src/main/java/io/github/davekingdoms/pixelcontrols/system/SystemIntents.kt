package io.github.davekingdoms.pixelcontrols.system

import android.content.ActivityNotFoundException
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import io.github.davekingdoms.pixelcontrols.MainActivity
import io.github.davekingdoms.pixelcontrols.log.Logger

/** Opens the pages of the system settings, also from the service. */
object SystemIntents {
    /** The list of the services: the page of a single one is only for system apps. */
    fun openAccessibility(context: Context) =
        open(context, Settings.ACTION_ACCESSIBILITY_SETTINGS)

    /** On HyperOS it holds the battery restrictions. */
    fun openAppInfo(context: Context) = start(
        context,
        Intent(
            Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
            Uri.fromParts("package", context.packageName, null),
        ),
    )

    /** The "Autostart" list of HyperOS, or the page of the app where there is none. */
    fun openAutostart(context: Context) {
        if (!start(context, Intent().setComponent(AutostartPage))) openAppInfo(context)
    }

    /** The list of the apps that may change Do Not Disturb and the ringer mode. */
    fun openDndAccess(context: Context) =
        open(context, Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS)

    /** The "Sounds" page of HyperOS (D-014). */
    fun openSoundSettings(context: Context) = open(context, Settings.ACTION_SOUND_SETTINGS)

    fun openApp(context: Context) = start(context, Intent(context, MainActivity::class.java))

    /** The system chooser of the audio output (S3). */
    fun openOutputSwitcher(context: Context) =
        start(context, Intent(context, OutputSwitcherActivity::class.java))

    private val AutostartPage = ComponentName(
        "com.miui.securitycenter",
        "com.miui.permcenter.autostart.AutoStartManagementActivity",
    )

    private fun open(context: Context, action: String) = start(context, Intent(action))

    private fun start(context: Context, intent: Intent): Boolean =
        try {
            // A service has no task of its own to open the page in.
            context.startActivity(intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
            true
        } catch (error: ActivityNotFoundException) {
            Logger.w("No settings page for $intent", error)
            false
        } catch (error: SecurityException) {
            Logger.w("Not allowed to open $intent", error)
            false
        }
}
