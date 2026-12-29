package io.github.davekingdoms.pixelcontrols

import android.content.Context
import androidx.datastore.preferences.preferencesDataStore
import io.github.davekingdoms.pixelcontrols.service.ServiceMonitor
import io.github.davekingdoms.pixelcontrols.settings.SettingsRepository
import io.github.davekingdoms.pixelcontrols.system.PermissionChecker
import io.github.davekingdoms.pixelcontrols.volume.AndroidAudioPort
import io.github.davekingdoms.pixelcontrols.volume.AudioRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/**
 * Objects shared by the accessibility service and the configuration app, which
 * run in the same process. Built by hand, without a DI library (D-016).
 */
class AppContainer(context: Context) {
    /** Lives as long as the process: for work that must outlive the service. */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    val settingsRepository = SettingsRepository(context.settingsDataStore, applicationScope)

    val serviceMonitor = ServiceMonitor(context.settingsDataStore, applicationScope)

    val permissions = PermissionChecker(context)

    val audioRepository = AudioRepository(AndroidAudioPort(context))
}
