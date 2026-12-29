package io.github.davekingdoms.pixelcontrols.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.fromHtml
import androidx.compose.ui.unit.dp
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.settings.AutoDismissChoicesMs
import io.github.davekingdoms.pixelcontrols.settings.Settings

/** What to do in the system page, and what the app does not do with the permission. */
@Composable
internal fun AccessibilityDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = onConfirm) { Text(stringResource(R.string.action_open_settings)) }
        },
        dismissButton = { CancelButton(onDismiss) },
        icon = {
            Icon(
                painter = painterResource(R.drawable.ic_accessibility_new),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
            )
        },
        title = { Text(stringResource(R.string.accessibility_dialog_title)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    AnnotatedString.fromHtml(
                        stringResource(R.string.accessibility_dialog_steps),
                    ),
                )
                Text(stringResource(R.string.accessibility_dialog_privacy))
            }
        },
    )
}

/** Choosing also closes, as in the system settings: there is nothing to confirm. */
@Composable
internal fun AutoDismissDialog(
    selectedMs: Int,
    onSelect: (Int) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { CancelButton(onDismiss) },
        title = { Text(stringResource(R.string.auto_dismiss)) },
        text = {
            Column(Modifier.selectableGroup()) {
                AutoDismissChoicesMs.forEach { choice ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .selectable(
                                selected = choice == selectedMs,
                                role = Role.RadioButton,
                                onClick = { onSelect(choice) },
                            ),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = choice == selectedMs, onClick = null)
                        Text(
                            text = stringResource(
                                if (choice == Settings().autoDismissMs) {
                                    R.string.auto_dismiss_choice_default
                                } else {
                                    R.string.auto_dismiss_choice
                                },
                                choice / 1_000,
                            ),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun CancelButton(onClick: () -> Unit) {
    TextButton(onClick = onClick) { Text(stringResource(R.string.action_cancel)) }
}
