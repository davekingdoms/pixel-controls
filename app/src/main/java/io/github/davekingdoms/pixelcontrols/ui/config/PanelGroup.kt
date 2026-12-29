package io.github.davekingdoms.pixelcontrols.ui.config

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Slider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.settings.Settings
import kotlin.math.abs

/** The settings of the popup (S4). */
@Composable
internal fun PanelGroup(settings: Settings, actions: MainPageActions) {
    var chooseAutoDismiss by rememberSaveable { mutableStateOf(false) }

    GroupHeader(stringResource(R.string.panel_header))
    SettingsGroup(
        {
            SettingsRow(
                title = stringResource(R.string.auto_dismiss),
                summary = stringResource(
                    R.string.auto_dismiss_after,
                    settings.autoDismissMs / 1_000,
                ),
                icon = R.drawable.ic_timer,
                onClick = { chooseAutoDismiss = true },
            )
        },
        {
            SettingsControlRow(
                title = stringResource(R.string.vertical_position),
                icon = R.drawable.ic_height,
            ) {
                PositionSlider(settings.popupVerticalBias, actions.onPositionChange)
            }
        },
    )

    if (chooseAutoDismiss) {
        AutoDismissDialog(
            selectedMs = settings.autoDismissMs,
            onSelect = {
                chooseAutoDismiss = false
                actions.onAutoDismissChange(it)
            },
            onDismiss = { chooseAutoDismiss = false },
        )
    }
}

/** Saves on release. Its sizes are the Material 3 defaults, the same of the Pixel settings. */
@Composable
private fun PositionSlider(saved: Float, onChange: (Float) -> Unit) {
    var position by remember(saved) { mutableFloatStateOf(saved) }
    val label = stringResource(R.string.vertical_position)
    Slider(
        value = position,
        onValueChange = { position = snapToCenter(it) },
        modifier = Modifier.semantics { contentDescription = label },
        onValueChangeFinished = { onChange(position) },
    )
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        RowSummary(stringResource(R.string.position_top))
        RowSummary(stringResource(R.string.position_center))
        RowSummary(stringResource(R.string.position_bottom))
    }
}

/** Without this, going back to the exact center would be a matter of luck. */
internal fun snapToCenter(position: Float): Float =
    if (abs(position - CENTER) < SNAP_DISTANCE) CENTER else position

private const val CENTER = 0.5f
private const val SNAP_DISTANCE = 0.03f
