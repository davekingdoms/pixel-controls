package io.github.davekingdoms.pixelcontrols.ui.volume

import android.graphics.Rect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import io.github.davekingdoms.pixelcontrols.overlay.OverlayState
import io.github.davekingdoms.pixelcontrols.settings.Settings
import io.github.davekingdoms.pixelcontrols.ui.theme.LocalVolumeColors
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.AudioState
import io.github.davekingdoms.pixelcontrols.volume.RingerMode
import io.github.davekingdoms.pixelcontrols.volume.StreamState
import io.github.davekingdoms.pixelcontrols.volume.VolumeStream
import kotlin.math.roundToInt
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Buttons are 40 dp inside a 50 dp touch area: half of the difference. */
private val TouchPadding = (VolumeTokens.ButtonPitch - VolumeTokens.ButtonSize) / 2

private val SettingsBottom = VolumeTokens.PopupPadding - TouchPadding
private val SliderBottom =
    VolumeTokens.PopupPadding + VolumeTokens.ButtonSize + VolumeTokens.ComponentSpacing
private val RingerBottom =
    SliderBottom + VolumeTokens.SliderLength + VolumeTokens.ComponentSpacing - TouchPadding

/** The second pill holds only a slider, level with the one of the popup. */
private val PillHeight = VolumeTokens.SliderLength + VolumeTokens.PopupPadding * 2
private val PillLift = SliderBottom - VolumeTokens.PopupPadding
private val PillPitch = VolumeTokens.PopupWidth + VolumeTokens.FloatingSliderSpacing

private val EntranceSpring = spring<Float>(dampingRatio = 0.9f, stiffness = 700f)
private val OverscrollSpring = spring<Float>(dampingRatio = 0.6f, stiffness = 800f)

/**
 * The volume popup (DESIGN.md §1.C.1): ringer button, slider of the active stream,
 * button of the full panel. The container grows upwards when the ringer selector
 * opens, while everything else stays still. During a call the media have a pill of
 * their own on the left (S1).
 *
 * @param onTouchChange true while a finger is on the popup.
 * @param onExitFinished the popup is out of the screen.
 * @param onBoundsChange where the popup and its pill take touches, in window pixels.
 */
@Composable
fun VolumePopup(
    audioState: StateFlow<AudioState>,
    overlayState: StateFlow<OverlayState>,
    settings: StateFlow<Settings>,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    onRingerTap: (RingerMode) -> Unit,
    onSettingsClick: () -> Unit,
    onTouchChange: (Boolean) -> Unit,
    onExitFinished: () -> Unit,
    onBoundsChange: (List<Rect>) -> Unit,
) {
    val audio by audioState.collectAsState()
    val overlay by overlayState.collectAsState()
    val currentSettings by settings.collectAsState()
    val selectorOpen = overlay == OverlayState.RINGER_SELECTOR
    val visible = selectorOpen || overlay == OverlayState.POPUP
    val entrance = animatePanel(visible, EntranceSpring, EntranceSpring, onExitFinished)
    val selectorProgress =
        animateRingerSelector(selectorOpen, visible, onScreen = visible || entrance != 0f)
    val secondaryStream = audio.secondaryStream
    var popupBounds by remember { mutableStateOf<Rect?>(null) }
    var pillBounds by remember { mutableStateOf<Rect?>(null) }
    val touchableBounds =
        listOfNotNull(popupBounds, pillBounds.takeIf { secondaryStream != null })
    SideEffect { if (touchableBounds.isNotEmpty()) onBoundsChange(touchableBounds) }
    val currentOnTouchChange by rememberUpdatedState(onTouchChange)

    val panelsWidth =
        VolumeTokens.PopupWidth + if (secondaryStream != null) PillPitch else 0.dp
    // The panels and their margin from the edge of the screen.
    val travel = panelsWidth + VolumeTokens.ScreenEdgeMargin
    val shiftX = with(LocalDensity.current) { travel.toPx() } * (1f - entrance)

    // As tall as the window, which is as tall as the screen without its bars.
    BoxWithConstraints(
        modifier = Modifier
            .width(panelsWidth + VolumeTokens.ScreenEdgeMargin * 2)
            .fillMaxHeight()
            .pointerInput(Unit) {
                awaitEachGesture {
                    // Before the children, which consume the touches.
                    awaitFirstDown(requireUnconsumed = false, PointerEventPass.Initial)
                    currentOnTouchChange(true)
                    try {
                        do {
                            val event = awaitPointerEvent(PointerEventPass.Initial)
                        } while (event.changes.any { it.pressed })
                    } finally {
                        currentOnTouchChange(false)
                    }
                }
            }
            .padding(horizontal = VolumeTokens.ScreenEdgeMargin),
        contentAlignment = Alignment.BottomEnd,
    ) {
        val bottom = popupBottom(maxHeight, currentSettings.popupVerticalBias)
        if (secondaryStream != null) {
            SecondaryPill(
                stream = secondaryStream,
                state = audio.streams.getValue(secondaryStream),
                onVolumeChange = onVolumeChange,
                shiftX = shiftX,
                onBoundsChange = { pillBounds = it },
                modifier = Modifier.padding(end = PillPitch, bottom = bottom + PillLift),
            )
        }
        val overscroll = rememberOverscroll()
        // The final place and size, not the animated ones: the window is updated only once.
        Box(
            Modifier
                .padding(bottom = bottom)
                .size(VolumeTokens.PopupWidth, popupHeight(if (selectorOpen) 1f else 0f))
                .onGloballyPositioned { popupBounds = it.pixelBoundsInWindow() },
        )
        Surface(
            modifier = Modifier
                .padding(bottom = bottom)
                .size(VolumeTokens.PopupWidth, popupHeight(selectorProgress))
                .graphicsLayer(translationX = shiftX, translationY = overscroll.offset),
            shape = RoundedCornerShape(VolumeTokens.PopupCorner),
            color = LocalVolumeColors.current.container,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = VolumeTokens.Elevation,
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                RingerButtons(
                    mode = audio.ringerMode,
                    selectorOpen = selectorOpen,
                    openProgress = selectorProgress,
                    onTap = onRingerTap,
                    modifier = Modifier.padding(bottom = RingerBottom),
                )
                VolumeSlider(
                    stream = audio.activeStream,
                    state = audio.streams.getValue(audio.activeStream),
                    onVolumeChange = onVolumeChange,
                    modifier = Modifier
                        .padding(bottom = SliderBottom)
                        .size(VolumeTokens.PopupWidth, VolumeTokens.SliderLength),
                    onOverscroll = overscroll::onExcess,
                )
                VolumeSettingsButton(
                    isPlaying = audio.isPlaying,
                    visible = visible,
                    onClick = onSettingsClick,
                    modifier = Modifier.padding(bottom = SettingsBottom),
                )
            }
        }
    }
}

/** The slider of one more stream, in a container of its own (S1). */
@Composable
private fun SecondaryPill(
    stream: VolumeStream,
    state: StreamState,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    shiftX: Float,
    onBoundsChange: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val overscroll = rememberOverscroll()
    Box(
        modifier
            .size(VolumeTokens.PopupWidth, PillHeight)
            .onGloballyPositioned { onBoundsChange(it.pixelBoundsInWindow()) },
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer(translationX = shiftX, translationY = overscroll.offset),
            shape = RoundedCornerShape(VolumeTokens.PopupCorner),
            color = LocalVolumeColors.current.container,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = VolumeTokens.Elevation,
        ) {
            VolumeSlider(
                stream = stream,
                state = state,
                onVolumeChange = onVolumeChange,
                modifier = Modifier
                    .padding(vertical = VolumeTokens.PopupPadding)
                    .fillMaxSize(),
                onOverscroll = overscroll::onExcess,
            )
        }
    }
}

/** Moves a panel after a finger that goes past the ends of its slider. */
private class Overscroll(private val scope: CoroutineScope, private val max: Float) {
    private val position = Animatable(0f)

    /**
     * Read it while composing and not in a layer block: Compose does not follow
     * what those read while the view is out of the window.
     */
    val offset: Float
        get() = position.value

    fun onExcess(excess: Float) {
        scope.launch {
            if (excess == 0f) {
                position.animateTo(0f, OverscrollSpring)
            } else {
                position.snapTo(overscrollOffset(excess, max))
            }
        }
    }
}

@Composable
private fun rememberOverscroll(): Overscroll {
    val scope = rememberCoroutineScope()
    val max = with(LocalDensity.current) { VolumeTokens.MaxOverscroll.toPx() }
    return remember(scope, max) { Overscroll(scope, max) }
}

private fun LayoutCoordinates.pixelBoundsInWindow(): Rect = boundsInWindow().run {
    Rect(left.roundToInt(), top.roundToInt(), right.roundToInt(), bottom.roundToInt())
}

/**
 * Distance of the popup from the bottom of the available height.
 *
 * @param bias 0 = as high as the open ringer selector allows, 0.5 = the closed
 *   popup in the middle, 1 = on the bottom.
 */
internal fun popupBottom(available: Dp, bias: Float): Dp {
    val lowest = VolumeTokens.ScreenEdgeMargin
    val center = ((available - popupHeight(0f)) / 2).coerceAtLeast(lowest)
    val highest = (available - popupHeight(1f) - lowest).coerceAtLeast(lowest)
    return if (bias <= 0.5f) {
        lerp(highest, center, bias * 2)
    } else {
        lerp(center, lowest, bias * 2 - 1)
    }
}

private fun popupHeight(selectorProgress: Float) =
    VolumeTokens.PopupHeight + VolumeTokens.ButtonPitch * selectorProgress
