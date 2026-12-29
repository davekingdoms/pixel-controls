package io.github.davekingdoms.pixelcontrols.ui.config

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.davekingdoms.pixelcontrols.AppContainer
import io.github.davekingdoms.pixelcontrols.service.ServiceHistory
import io.github.davekingdoms.pixelcontrols.service.ServiceStatus
import io.github.davekingdoms.pixelcontrols.system.SystemIntents
import kotlinx.coroutines.delay

/** The configuration app (DESIGN.md §1.C.3b): the main page and "Diagnostics". */
@Composable
fun ConfigApp(container: AppContainer) {
    val context = LocalContext.current
    val settings by container.settingsRepository.settings.collectAsStateWithLifecycle()
    val connected by container.serviceMonitor.connected.collectAsStateWithLifecycle()
    val history by container.serviceMonitor.history
        .collectAsStateWithLifecycle(initialValue = ServiceHistory())

    // Nothing announces a change of these: read them again when the user comes
    // back from the system settings, and when the service comes or goes.
    var permissions by remember { mutableStateOf(container.permissions.read()) }
    LifecycleResumeEffect(Unit) {
        permissions = container.permissions.read()
        onPauseOrDispose { }
    }
    LaunchedEffect(connected) { permissions = container.permissions.read() }

    val waitedEnough by produceState(false, permissions.serviceEnabled, connected) {
        value = false
        if (permissions.serviceEnabled && !connected) {
            delay(ServiceStatus.STARTING_TIMEOUT_MS)
            value = true
        }
    }
    val status = ServiceStatus.of(permissions.serviceEnabled, connected, waitedEnough)

    var showDiagnostics by rememberSaveable { mutableStateOf(false) }
    if (showDiagnostics) {
        BackHandler { showDiagnostics = false }
        DiagnosticsPage(
            status = status,
            history = history,
            canTurnServiceOn = permissions.canTurnServiceOn,
            onBack = { showDiagnostics = false },
        )
    } else {
        MainPage(
            status = status,
            permissions = permissions,
            settings = settings,
            actions = MainPageActions(
                onTry = container.serviceMonitor::tryPopup,
                onTurnOn = {
                    if (!container.permissions.turnServiceOn()) {
                        SystemIntents.openAccessibility(context)
                    }
                    permissions = container.permissions.read()
                },
                onOpenAccessibility = { SystemIntents.openAccessibility(context) },
                onOpenDndAccess = { SystemIntents.openDndAccess(context) },
                onOpenAppInfo = { SystemIntents.openAppInfo(context) },
                onOpenAutostart = { SystemIntents.openAutostart(context) },
                onBatteryDone = container.settingsRepository::setBatteryDone,
                onAutostartDone = container.settingsRepository::setAutostartDone,
                onAutoDismissChange = container.settingsRepository::setAutoDismissMs,
                onPositionChange = container.settingsRepository::setPopupVerticalBias,
                onOpenDiagnostics = { showDiagnostics = true },
            ),
        )
    }
}
