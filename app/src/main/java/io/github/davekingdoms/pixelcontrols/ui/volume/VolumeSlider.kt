package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.AbsoluteAlignment
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.setProgress
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.StreamState
import io.github.davekingdoms.pixelcontrols.volume.VolumeStream
import kotlinx.coroutines.launch

private val HandleSpace = VolumeTokens.HandleThickness + VolumeTokens.HandleGap * 2

/** Length of empty track that the icon needs to stay on it. */
private val IconRoom = VolumeTokens.IconSize + VolumeTokens.IconInset * 2

private val ValueSpring =
    spring<Float>(Spring.DampingRatioNoBouncy, Spring.StiffnessMedium)

/**
 * Slider of a stream (DESIGN.md §1.C.1 and §1.C.3): vertical in the popup, with the
 * maximum at the top; in the full panel the same one turned clockwise, with the
 * maximum on the right. It takes touches on its whole area: a tap moves the handle
 * there, a drag follows the finger.
 *
 * The handle follows the finger continuously; once released, it settles on the
 * real volume, which moves in system steps.
 *
 * @param onVolumeChange called only when the finger reaches another system step.
 * @param onOverscroll how many pixels a finger is past the end where the handle
 *   stops, in the direction of the screen axis; zero when it goes back or leaves.
 */
@Composable
fun VolumeSlider(
    stream: VolumeStream,
    state: StreamState,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    modifier: Modifier = Modifier,
    orientation: Orientation = Orientation.Vertical,
    onOverscroll: (Float) -> Unit = {},
) {
    val vertical = orientation == Orientation.Vertical
    val currentStream by rememberUpdatedState(stream)
    val currentState by rememberUpdatedState(state)
    val currentOnVolumeChange by rememberUpdatedState(onVolumeChange)
    val currentOnOverscroll by rememberUpdatedState(onOverscroll)
    val placement = remember { SliderPlacement() }
    val scope = rememberCoroutineScope()
    val position = remember { Animatable(state.fraction) }
    var dragging by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        snapshotFlow { if (dragging) null else currentState.fraction }.collect { target ->
            if (target != null) {
                // In a separate coroutine: a new step takes over while the previous
                // one is still moving, and keeps its velocity.
                scope.launch { position.animateTo(target, ValueSpring) }
            }
        }
    }

    // Read here and not while drawing: Compose does not follow what the drawing
    // reads while the view is out of the window.
    val fraction = position.value
    val label = stringResource(stream.label)

    BoxWithConstraints(
        modifier = modifier
            .clearAndSetSemantics {
                contentDescription = label
                progressBarRangeInfo = ProgressBarRangeInfo(currentState.fraction, 0f..1f)
                setProgress { target ->
                    currentOnVolumeChange(currentStream, currentState.volumeAt(target))
                    true
                }
            }
            .onGloballyPositioned { placement.coordinates = it }
            .pointerInput(vertical) {
                awaitEachGesture {
                    val down = awaitFirstDown()
                    val length = (if (vertical) size.height else size.width).toFloat()
                    val geometry = SliderGeometry(length, HandleSpace.toPx())
                    val draggedStream = currentStream
                    var lastVolume = currentState.volume
                    // The overscroll moves the slider under the finger: positions
                    // count from where the slider was when the finger went down.
                    val origin = placement.toWindow(Offset.Zero)
                    fun moveTo(local: Offset) {
                        val finger = placement.toWindow(local) - origin
                        val fromMaximum = if (vertical) finger.y else length - finger.x
                        val target = geometry.fractionAt(fromMaximum)
                            .coerceAtLeast(currentState.minFraction)
                        scope.launch { position.snapTo(target) }
                        val excess = geometry.excessAt(fromMaximum, currentState.minFraction)
                        currentOnOverscroll(if (vertical) excess else -excess)
                        val volume = currentState.volumeAt(target)
                        // A call may start or end under the finger.
                        if (volume != lastVolume && currentStream == draggedStream) {
                            lastVolume = volume
                            currentOnVolumeChange(draggedStream, volume)
                        }
                    }
                    dragging = true
                    try {
                        down.consume()
                        moveTo(down.position)
                        while (true) {
                            val change = awaitPointerEvent().changes.find { it.id == down.id }
                            if (change == null || !change.pressed) break
                            change.consume()
                            moveTo(change.position)
                        }
                    } finally {
                        dragging = false
                        currentOnOverscroll(0f)
                    }
                }
            },
        contentAlignment = if (vertical) Alignment.TopCenter else AbsoluteAlignment.CenterRight,
    ) {
        val colors = MaterialTheme.colorScheme
        Canvas(Modifier.fillMaxSize()) {
            val handleThickness = if (dragging) {
                VolumeTokens.HandlePressedThickness
            } else {
                VolumeTokens.HandleThickness
            }
            withTransform({
                if (!vertical) {
                    // The top edge becomes the right one.
                    translate(left = size.width)
                    rotate(degrees = 90f, pivot = Offset.Zero)
                }
            }) {
                drawSlider(
                    length = if (vertical) size.height else size.width,
                    breadth = if (vertical) size.width else size.height,
                    fraction = fraction,
                    handleThickness = handleThickness,
                    trackColor = colors.surfaceContainerHighest,
                    fillColor = colors.primary,
                )
            }
        }

        val icon = painterResource(stream.icon(state.isSilent))
        val geometry = with(LocalDensity.current) {
            SliderGeometry((if (vertical) maxHeight else maxWidth).toPx(), HandleSpace.toPx())
        }
        val (emptyEnd, fillStart) = with(LocalDensity.current) {
            geometry.emptyEnd(fraction).toDp() to geometry.fillStart(fraction).toDp()
        }
        val onTrack = emptyEnd >= IconRoom
        StreamIcon(visible = onTrack, vertical = vertical, fromMaximum = 0.dp) {
            Icon(icon, contentDescription = null, tint = colors.primary)
        }
        StreamIcon(visible = !onTrack, vertical = vertical, fromMaximum = fillStart) {
            Icon(icon, contentDescription = null, tint = colors.onPrimary)
        }
    }
}

/** Where the slider is now; not a state, because only the gestures read it. */
private class SliderPlacement {
    var coordinates: LayoutCoordinates? = null

    fun toWindow(local: Offset): Offset =
        coordinates?.takeIf { it.isAttached }?.localToWindow(local) ?: local
}

/** One of the two copies of the icon: on the empty track or inside the fill. */
@Composable
private fun StreamIcon(
    visible: Boolean,
    vertical: Boolean,
    fromMaximum: Dp,
    icon: @Composable () -> Unit,
) {
    val alpha by animateFloatAsState(
        targetValue = if (visible) 1f else 0f,
        animationSpec = if (visible) tween(100, delayMillis = 33) else tween(50),
        label = "stream icon",
    )
    if (alpha == 0f) return
    val distance = fromMaximum + VolumeTokens.IconInset
    Box(
        Modifier
            .absoluteOffset(
                x = if (vertical) 0.dp else -distance,
                y = if (vertical) distance else 0.dp,
            )
            .size(VolumeTokens.IconSize)
            .alpha(alpha),
    ) {
        icon()
    }
}

/** Draws the slider as a vertical one, from the origin. */
private fun DrawScope.drawSlider(
    length: Float,
    breadth: Float,
    fraction: Float,
    handleThickness: Dp,
    trackColor: Color,
    fillColor: Color,
) {
    val geometry = SliderGeometry(length, HandleSpace.toPx())
    val trackWidth = VolumeTokens.TrackThickness.toPx()
    val left = (breadth - trackWidth) / 2
    val inner = VolumeTokens.TrackInnerCorner.toPx()
    val outline = Path().apply {
        addRoundRect(
            RoundRect(
                Rect(Offset(left, 0f), Size(trackWidth, length)),
                CornerRadius(VolumeTokens.TrackOuterCorner.toPx()),
            ),
        )
    }

    fun segment(color: Color, top: Float, bottom: Float) = drawRoundRect(
        color = color,
        topLeft = Offset(left, top),
        size = Size(trackWidth, bottom - top),
        cornerRadius = CornerRadius(inner),
    )

    // The outline gives the large corners at the two ends. The segments go past
    // the ends, so that only their inner corners show.
    clipPath(outline) {
        val emptyEnd = geometry.emptyEnd(fraction)
        val fillStart = geometry.fillStart(fraction)
        if (emptyEnd > 0f) segment(trackColor, top = -inner, bottom = emptyEnd)
        if (fillStart < length) {
            segment(fillColor, top = fillStart, bottom = length + inner)
        }
    }

    val thickness = handleThickness.toPx()
    val handleLength = VolumeTokens.HandleLength.toPx()
    drawRoundRect(
        color = fillColor,
        topLeft = Offset(
            x = (breadth - handleLength) / 2,
            y = geometry.handleCenter(fraction) - thickness / 2,
        ),
        size = Size(handleLength, thickness),
        cornerRadius = CornerRadius(thickness / 2),
    )
}
