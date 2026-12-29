@file:OptIn(ExperimentalMaterial3Api::class)

package io.github.davekingdoms.pixelcontrols.ui.config

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LargeTopAppBar
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import io.github.davekingdoms.pixelcontrols.BuildConfig
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.service.ServiceStatus
import io.github.davekingdoms.pixelcontrols.settings.Settings
import io.github.davekingdoms.pixelcontrols.system.Permissions

internal class MainPageActions(
    val onTry: () -> Unit,
    /** Turns the service on without the system settings (C3). */
    val onTurnOn: () -> Unit,
    val onOpenAccessibility: () -> Unit,
    val onOpenDndAccess: () -> Unit,
    val onOpenAppInfo: () -> Unit,
    val onOpenAutostart: () -> Unit,
    val onBatteryDone: (Boolean) -> Unit,
    val onAutostartDone: (Boolean) -> Unit,
    val onAutoDismissChange: (Int) -> Unit,
    val onPositionChange: (Float) -> Unit,
    val onOpenDiagnostics: () -> Unit,
)

@Composable
internal fun MainPage(
    status: ServiceStatus,
    permissions: Permissions,
    settings: Settings,
    actions: MainPageActions,
) {
    var explainAccessibility by rememberSaveable { mutableStateOf(false) }
    val turnOn: () -> Unit = {
        if (permissions.canTurnServiceOn) actions.onTurnOn() else explainAccessibility = true
    }

    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
    SettingsPage(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            LargeTopAppBar(
                title = { PageTitle() },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                    scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                scrollBehavior = scrollBehavior,
            )
        },
    ) {
        StatusCard(
            status = status,
            canTurnServiceOn = permissions.canTurnServiceOn,
            onTry = actions.onTry,
            onTurnOn = turnOn,
            onOpenAccessibility = actions.onOpenAccessibility,
        )
        SetupGroup(permissions, settings, actions, onTurnOn = turnOn)
        PanelGroup(settings, actions)
        GroupHeader(stringResource(R.string.about_header))
        SettingsGroup(
            {
                SettingsRow(
                    title = stringResource(R.string.diagnostics),
                    summary = stringResource(R.string.diagnostics_text),
                    icon = R.drawable.ic_monitoring,
                    onClick = actions.onOpenDiagnostics,
                ) {
                    RowIcon(R.drawable.ic_chevron_right)
                }
            },
            {
                SettingsRow(
                    title = stringResource(R.string.version),
                    summary = BuildConfig.VERSION_NAME,
                    icon = R.drawable.ic_info,
                )
            },
        )
    }

    if (explainAccessibility) {
        AccessibilityDialog(
            onConfirm = {
                explainAccessibility = false
                actions.onOpenAccessibility()
            },
            onDismiss = { explainAccessibility = false },
        )
    }
}

/**
 * The bar shows the title twice, each time in a style of its own, and fades from
 * one to the other. The large one here is larger than its default (28 sp).
 */
@Composable
private fun PageTitle() {
    val typography = MaterialTheme.typography
    val isLarge = LocalTextStyle.current.fontSize == typography.headlineMedium.fontSize
    Text(
        text = stringResource(R.string.app_name),
        style = if (isLarge) typography.displaySmall else typography.titleLarge,
    )
}
