package io.github.davekingdoms.pixelcontrols.ui.config

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.service.ServiceHistory
import io.github.davekingdoms.pixelcontrols.service.ServiceStatus
import io.github.davekingdoms.pixelcontrols.system.SystemPalette
import java.time.ZoneId
import java.util.Date

/** What helps to understand why the panel does not open, without a PC. */
@Composable
internal fun DiagnosticsPage(
    status: ServiceStatus,
    history: ServiceHistory,
    canTurnServiceOn: Boolean,
    onBack: () -> Unit,
) {
    val context = LocalContext.current
    SettingsPage(topBar = { SubpageBar(stringResource(R.string.diagnostics), onBack) }) {
        GroupHeader(stringResource(R.string.diagnostics_service))
        SettingsGroup(
            {
                SettingsRow(
                    title = stringResource(R.string.diagnostics_status),
                    summary = stringResource(status.summary),
                )
            },
            {
                SettingsRow(
                    title = stringResource(R.string.diagnostics_last_connection),
                    summary = eventTime(history.lastConnectedAt),
                )
            },
            {
                SettingsRow(
                    title = stringResource(R.string.diagnostics_last_disconnection),
                    summary = eventTime(history.lastDisconnectedAt),
                )
            },
            {
                SettingsRow(
                    title = stringResource(R.string.diagnostics_connection_count),
                    summary = history.connectionCount.toString(),
                )
            },
        )

        GroupHeader(stringResource(R.string.diagnostics_checks))
        SettingsGroup(
            {
                SettingsRow(
                    title = stringResource(R.string.diagnostics_colors),
                    summary = stringResource(
                        R.string.diagnostics_colors_text,
                        SystemPalette.read(context).first().second,
                    ),
                )
            },
            { OneTapRow(canTurnServiceOn) },
        )

        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            RowIcon(R.drawable.ic_info)
            RowSummary(stringResource(R.string.diagnostics_advanced_protection))
        }
    }
}

private val ServiceStatus.summary: Int
    get() = when (this) {
        ServiceStatus.ACTIVE -> R.string.diagnostics_status_active
        ServiceStatus.STARTING, ServiceStatus.STUCK -> R.string.diagnostics_status_not_connected
        ServiceStatus.DISABLED -> R.string.diagnostics_status_disabled
    }

/** Whether the app may turn its service on again by itself (C3), and how to allow it. */
@Composable
private fun OneTapRow(available: Boolean) {
    val title = stringResource(R.string.diagnostics_one_tap)
    if (available) {
        SettingsRow(title, stringResource(R.string.diagnostics_one_tap_available)) {
            GrantedIcon()
        }
        return
    }
    val context = LocalContext.current
    val command = "adb shell pm grant ${context.packageName} " +
        "android.permission.WRITE_SECURE_SETTINGS"
    SettingsRow(title, stringResource(R.string.diagnostics_one_tap_missing, command)) {
        IconButton(onClick = { copy(context, command) }) {
            Icon(
                painter = painterResource(R.drawable.ic_content_copy),
                contentDescription = stringResource(R.string.action_copy_command),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun SubpageBar(title: String, onBack: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .height(72.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilledIconButton(
            onClick = onBack,
            modifier = Modifier.size(40.dp),
            colors = IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                contentColor = MaterialTheme.colorScheme.onSurface,
            ),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_back),
                contentDescription = stringResource(R.string.action_back),
            )
        }
        Text(
            text = title,
            modifier = Modifier.semantics { heading() },
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}

@Composable
private fun eventTime(eventMs: Long?): String {
    if (eventMs == null) return stringResource(R.string.diagnostics_never)
    val context = LocalContext.current
    val time = DateFormat.getTimeFormat(context).format(Date(eventMs))
    return when (EventDay.of(eventMs, System.currentTimeMillis(), ZoneId.systemDefault())) {
        EventDay.TODAY -> stringResource(R.string.time_today, time)
        EventDay.YESTERDAY -> stringResource(R.string.time_yesterday, time)
        EventDay.OTHER -> DateUtils.formatDateTime(
            context,
            eventMs,
            DateUtils.FORMAT_SHOW_DATE or
                DateUtils.FORMAT_SHOW_TIME or
                DateUtils.FORMAT_ABBREV_MONTH,
        )
    }
}

/** The system itself shows that something was copied. */
private fun copy(context: Context, text: String) {
    context.getSystemService(ClipboardManager::class.java)
        .setPrimaryClip(ClipData.newPlainText("adb", text))
}
