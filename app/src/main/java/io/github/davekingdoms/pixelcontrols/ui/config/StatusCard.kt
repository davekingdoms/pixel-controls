package io.github.davekingdoms.pixelcontrols.ui.config

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.service.ServiceStatus

private val ButtonPadding = PaddingValues(horizontal = 20.dp)

/**
 * Tells whether the volume keys work, and what to do when they do not.
 *
 * @param canTurnServiceOn the app itself can do it (C3).
 */
@Composable
internal fun StatusCard(
    status: ServiceStatus,
    canTurnServiceOn: Boolean,
    onTry: () -> Unit,
    onTurnOn: () -> Unit,
    onOpenAccessibility: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    when (status) {
        ServiceStatus.ACTIVE -> CardLayout(
            title = stringResource(R.string.status_active),
            text = stringResource(R.string.status_active_text),
            container = colors.primaryContainer,
            content = colors.onPrimaryContainer,
            leading = { CircleIcon(R.drawable.ic_check, colors.primary, colors.onPrimary) },
        ) {
            Button(onClick = onTry, contentPadding = ButtonPadding) {
                Icon(
                    painter = painterResource(R.drawable.ic_play_arrow),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(stringResource(R.string.action_try))
            }
        }

        ServiceStatus.STARTING -> CardLayout(
            title = stringResource(R.string.status_starting),
            text = null,
            container = colors.secondaryContainer,
            content = colors.onSecondaryContainer,
            leading = {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(48.dp)
                        .padding(8.dp),
                    color = colors.onSecondaryContainer,
                )
            },
        )

        ServiceStatus.STUCK -> ProblemCard(
            title = stringResource(R.string.status_stuck),
            text = stringResource(R.string.status_stuck_text),
            button = stringResource(R.string.action_open),
            onClick = onOpenAccessibility,
        )

        ServiceStatus.DISABLED -> ProblemCard(
            title = stringResource(R.string.status_disabled),
            text = stringResource(
                if (canTurnServiceOn) {
                    R.string.status_disabled_one_tap_text
                } else {
                    R.string.status_disabled_text
                },
            ),
            button = stringResource(
                if (canTurnServiceOn) R.string.action_turn_on_again else R.string.action_turn_on,
            ),
            onClick = onTurnOn,
        )
    }
}

@Composable
private fun ProblemCard(title: String, text: String, button: String, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    CardLayout(
        title = title,
        text = text,
        container = colors.errorContainer,
        content = colors.onErrorContainer,
        leading = { CircleIcon(R.drawable.ic_priority_high, colors.error, colors.onError) },
    ) {
        Button(
            onClick = onClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = colors.error,
                contentColor = colors.onError,
            ),
            contentPadding = ButtonPadding,
        ) {
            Text(button)
        }
    }
}

@Composable
private fun CardLayout(
    title: String,
    text: String?,
    container: Color,
    content: Color,
    leading: @Composable () -> Unit,
    button: @Composable () -> Unit = {},
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = container,
        contentColor = content,
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            leading()
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(title, style = MaterialTheme.typography.titleLarge)
                if (text != null) Text(text, style = MaterialTheme.typography.bodyMedium)
            }
            button()
        }
    }
}

@Composable
private fun CircleIcon(@DrawableRes icon: Int, container: Color, content: Color) {
    Surface(shape = CircleShape, color = container, contentColor = content) {
        Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
            Icon(painterResource(icon), contentDescription = null)
        }
    }
}
