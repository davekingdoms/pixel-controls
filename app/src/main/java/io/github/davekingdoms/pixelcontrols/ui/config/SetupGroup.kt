package io.github.davekingdoms.pixelcontrols.ui.config

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.settings.Settings
import io.github.davekingdoms.pixelcontrols.system.Permissions

/** The onboarding: four things to do, then a single row that opens them again. */
@Composable
internal fun SetupGroup(
    permissions: Permissions,
    settings: Settings,
    actions: MainPageActions,
    onTurnOn: () -> Unit,
) {
    val steps = listOf(
        permissions.serviceEnabled,
        permissions.dndAccess,
        settings.batteryDone,
        settings.autostartDone,
    )
    val done = steps.count { it }
    val complete = done == steps.size
    val progress = stringResource(R.string.setup_progress, done, steps.size)
    var expanded by rememberSaveable { mutableStateOf(false) }

    val summaryRow: @Composable () -> Unit = {
        SettingsRow(
            title = stringResource(R.string.setup_complete),
            summary = stringResource(
                if (expanded) R.string.setup_complete_close else R.string.setup_complete_open,
                progress,
            ),
            icon = R.drawable.ic_task_alt,
            onClick = { expanded = !expanded },
        ) {
            RowIcon(
                if (expanded) {
                    R.drawable.ic_keyboard_arrow_up
                } else {
                    R.drawable.ic_keyboard_arrow_down
                },
            )
        }
    }
    val stepRows = arrayOf<@Composable () -> Unit>(
        {
            GrantRow(
                title = R.string.setup_accessibility,
                missing = R.string.setup_accessibility_missing,
                granted = R.string.setup_accessibility_granted,
                icon = R.drawable.ic_accessibility_new,
                button = R.string.action_turn_on,
                isGranted = permissions.serviceEnabled,
                onClick = onTurnOn,
            )
        },
        {
            GrantRow(
                title = R.string.setup_dnd,
                missing = R.string.setup_dnd_missing,
                granted = R.string.setup_dnd_granted,
                icon = R.drawable.ic_do_not_disturb_on,
                button = R.string.action_grant,
                isGranted = permissions.dndAccess,
                onClick = actions.onOpenDndAccess,
            )
        },
        {
            ManualRow(
                title = R.string.setup_battery,
                text = R.string.setup_battery_text,
                icon = R.drawable.ic_battery_full,
                done = settings.batteryDone,
                onOpen = actions.onOpenAppInfo,
                onDoneChange = actions.onBatteryDone,
            )
        },
        {
            ManualRow(
                title = R.string.setup_autostart,
                text = R.string.setup_autostart_text,
                icon = R.drawable.ic_restart_alt,
                done = settings.autostartDone,
                onOpen = actions.onOpenAutostart,
                onDoneChange = actions.onAutostartDone,
            )
        },
    )

    GroupHeader(
        title = stringResource(R.string.setup_header),
        detail = progress.takeUnless { complete },
    )
    when {
        !complete -> SettingsGroup(*stepRows)
        expanded -> SettingsGroup(summaryRow, *stepRows)
        else -> SettingsGroup(summaryRow)
    }
}

/** A permission that the app can check by itself. */
@Composable
private fun GrantRow(
    @StringRes title: Int,
    @StringRes missing: Int,
    @StringRes granted: Int,
    @DrawableRes icon: Int,
    @StringRes button: Int,
    isGranted: Boolean,
    onClick: () -> Unit,
) {
    SettingsRow(
        title = stringResource(title),
        summary = stringResource(if (isGranted) granted else missing),
        icon = icon,
    ) {
        if (isGranted) GrantedIcon() else RowButton(stringResource(button), onClick)
    }
}

/** Without a description: the text of the row already says it. */
@Composable
internal fun GrantedIcon() {
    Icon(
        painter = painterResource(R.drawable.ic_check_circle),
        contentDescription = null,
        tint = MaterialTheme.colorScheme.primary,
    )
}

/** A HyperOS setting that no API can read: the user ticks it. */
@Composable
private fun ManualRow(
    @StringRes title: Int,
    @StringRes text: Int,
    @DrawableRes icon: Int,
    done: Boolean,
    onOpen: () -> Unit,
    onDoneChange: (Boolean) -> Unit,
) {
    val label = stringResource(title)
    SettingsRow(title = label, summary = stringResource(text), icon = icon) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            RowButton(stringResource(R.string.action_open), onOpen)
            Checkbox(
                checked = done,
                onCheckedChange = onDoneChange,
                modifier = Modifier.semantics { contentDescription = label },
            )
        }
    }
}
