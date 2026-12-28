package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.zIndex
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.overlay.RingerSelector
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.RingerMode

// Material 3 "emphasized decelerate" and "emphasized".
private val OpenEasing = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1f)
private val CloseEasing = CubicBezierEasing(0.2f, 0f, 0f, 1f)

/** Fixed order, from the bottom (D-023): sound next to the slider, silent above. */
private val RowsFromBottom = listOf(RingerMode.SOUND, RingerMode.SILENT)

/**
 * How open the ringer selector is, from 0 to 1.
 *
 * @param visible false from when the popup starts to close: the selector stops.
 * @param onScreen false once the popup is out: the next one starts closed.
 */
@Composable
fun animateRingerSelector(open: Boolean, visible: Boolean, onScreen: Boolean): Float {
    val progress = remember { Animatable(0f) }
    LaunchedEffect(open, visible, onScreen) {
        when {
            !onScreen -> progress.snapTo(0f)
            !visible -> Unit
            open -> progress.animateTo(1f, tween(RingerSelector.TRANSITION_MS, easing = OpenEasing))
            else -> progress.animateTo(0f, tween(RingerSelector.TRANSITION_MS, easing = CloseEasing))
        }
    }
    return progress.value
}

/**
 * Ringer button of the popup. Closed, it shows the current mode; while the selector
 * opens, that button moves to its fixed row and the other one appears (M4).
 *
 * @param openProgress from [animateRingerSelector].
 */
@Composable
fun RingerButtons(
    mode: RingerMode,
    selectorOpen: Boolean,
    openProgress: Float,
    onTap: (RingerMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier, contentAlignment = Alignment.BottomCenter) {
        RowsFromBottom.forEachIndexed { row, buttonMode ->
            val selected = buttonMode == mode
            if (!selected && openProgress == 0f) return@forEachIndexed
            val rise = VolumeTokens.ButtonPitch * row * (if (selected) openProgress else 1f)
            key(buttonMode) {
                RingerButton(
                    mode = buttonMode,
                    selected = selected,
                    enabled = selected || selectorOpen,
                    onClick = { onTap(buttonMode) },
                    modifier = Modifier
                        // While closing, the chosen button slides over the other one.
                        .zIndex(if (selected) 1f else 0f)
                        // Before alpha, which clips to the bounds it finds.
                        .offset(y = -rise)
                        .alpha(if (selected) 1f else openProgress),
                )
            }
        }
    }
}

@Composable
private fun RingerButton(
    mode: RingerMode,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val corner by animateDpAsState(
        targetValue = if (selected) {
            VolumeTokens.ButtonSize / 2
        } else {
            VolumeTokens.RingerUnselectedCorner
        },
        animationSpec = spring(dampingRatio = 0.6f, stiffness = 800f),
        label = "ringer corner",
    )
    val background by animateRingerColor(
        if (selected) colors.primary else colors.surfaceContainerHighest,
    )
    val content by animateRingerColor(if (selected) colors.onPrimary else colors.onSurface)
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .size(VolumeTokens.PopupWidth, VolumeTokens.ButtonPitch)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { this.selected = selected },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(VolumeTokens.ButtonSize)
                .clip(RoundedCornerShape(corner))
                .background(background)
                .indication(interactionSource, ripple()),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(
                    when (mode) {
                        RingerMode.SOUND -> R.drawable.ic_notifications_active
                        RingerMode.SILENT -> R.drawable.ic_notifications_off
                    },
                ),
                contentDescription = stringResource(
                    when (mode) {
                        RingerMode.SOUND -> R.string.ringer_sound
                        RingerMode.SILENT -> R.string.ringer_silent
                    },
                ),
                tint = content,
            )
        }
    }
}

@Composable
private fun animateRingerColor(target: Color) = animateColorAsState(
    targetValue = target,
    animationSpec = spring(dampingRatio = 1f, stiffness = 3_800f),
    label = "ringer color",
)
