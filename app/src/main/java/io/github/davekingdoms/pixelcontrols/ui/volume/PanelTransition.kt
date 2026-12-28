package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationSpec
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState

/**
 * How much of a panel has entered the screen, from 0 to 1. A change of [visible]
 * in the middle of a movement turns it back from where it is.
 *
 * @param onExitFinished the panel is out of the screen: its window can go.
 */
@Composable
fun animatePanel(
    visible: Boolean,
    enterSpec: AnimationSpec<Float>,
    exitSpec: AnimationSpec<Float>,
    onExitFinished: () -> Unit,
): Float {
    // Content rebuilt while on screen (rotation, theme) does not enter again.
    val progress = remember { Animatable(if (visible) 1f else 0f) }
    val currentOnExitFinished by rememberUpdatedState(onExitFinished)
    LaunchedEffect(visible) {
        if (visible) {
            progress.animateTo(1f, enterSpec)
        } else {
            progress.animateTo(0f, exitSpec)
            currentOnExitFinished()
        }
    }
    return progress.value
}
