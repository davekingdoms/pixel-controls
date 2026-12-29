package io.github.davekingdoms.pixelcontrols.system

import android.Manifest
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.provider.Settings
import io.github.davekingdoms.pixelcontrols.log.Logger
import io.github.davekingdoms.pixelcontrols.service.PixelControlsAccessibilityService

/** What the user granted to the app, at one moment. */
data class Permissions(
    /** Turned on in the system settings; it may still be disconnected. */
    val serviceEnabled: Boolean,
    val dndAccess: Boolean,
    /** WRITE_SECURE_SETTINGS, granted from adb (C3). */
    val canTurnServiceOn: Boolean,
)

class PermissionChecker(private val context: Context) {
    private val serviceClass = PixelControlsAccessibilityService::class.java.name

    // AccessibilityManager lists only the services that are connected.
    private var enabledServices: String?
        get() = Settings.Secure.getString(
            context.contentResolver,
            Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
        )
        set(value) {
            Settings.Secure.putString(
                context.contentResolver,
                Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES,
                value,
            )
        }

    fun read() = Permissions(
        serviceEnabled = EnabledServices(enabledServices)
            .contains(context.packageName, serviceClass),
        dndAccess = context.getSystemService(NotificationManager::class.java)
            .isNotificationPolicyAccessGranted,
        canTurnServiceOn = context.checkSelfPermission(
            Manifest.permission.WRITE_SECURE_SETTINGS,
        ) == PackageManager.PERMISSION_GRANTED,
    )

    /** Only after a tap of the user (D-018). */
    fun turnServiceOn(): Boolean = try {
        enabledServices = EnabledServices(enabledServices).plus(context.packageName, serviceClass)
        Settings.Secure.putInt(
            context.contentResolver,
            Settings.Secure.ACCESSIBILITY_ENABLED,
            1,
        )
    } catch (error: SecurityException) {
        Logger.w("The service cannot be turned on from the app", error)
        false
    }
}
