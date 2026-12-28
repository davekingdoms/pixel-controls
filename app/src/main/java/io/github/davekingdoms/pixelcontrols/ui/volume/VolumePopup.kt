package io.github.davekingdoms.pixelcontrols.ui.volume

import android.graphics.Rect
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import io.github.davekingdoms.pixelcontrols.overlay.OverlayState
import io.github.davekingdoms.pixelcontrols.ui.theme.LocalVolumeColors
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.AudioState
import io.github.davekingdoms.pixelcontrols.volume.RingerMode
import io.github.davekingdoms.pixelcontrols.volume.VolumeStream
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Buttons are 40 dp inside a 50 dp touch area: half of the difference. */
private val TouchPadding = (VolumeTokens.ButtonPitch - VolumeTokens.ButtonSize) / 2

private val SettingsBottom = VolumeTokens.PopupPadding - TouchPadding
private val SliderBottom =
    VolumeTokens.PopupPadding + VolumeTokens.ButtonSize + VolumeTokens.ComponentSpacing
private val RingerBottom =
    SliderBottom + VolumeTokens.SliderLength + VolumeTokens.ComponentSpacing - TouchPadding

/**
 * Transparent space above the popup, for the ringer selector and the shadow. The
 * same space is left below, so that the popup stays in the middle of the window.
 * It also holds the overscroll.
 */
private val VerticalReserve =
    VolumeTokens.ButtonPitch + VolumeTokens.MaxOverscroll + VolumeTokens.ScreenEdgeMargin

private val WindowWidth = VolumeTokens.PopupWidth + VolumeTokens.ScreenEdgeMargin * 2

/** The popup and its margin from the edge of the screen. */
private val EntranceTravel = VolumeTokens.PopupWidth + VolumeTokens.ScreenEdgeMargin

private val EntranceSpring = spring<Float>(dampingRatio = 0.9f, stiffness = 700f)
private val OverscrollSpring = spring<Float>(dampingRatio = 0.6f, stiffness = 800f)

/**
 * The volume popup (DESIGN.md §1.C.1): ringer button, slider of the active stream,
 * button of the full panel. The container grows upwards when the ringer selector
 * opens, while everything else stays still.
 *
 * @param onTouchChange true while a finger is on the popup.
 * @param onExitFinished the popup is out of the screen.
 * @param onBoundsChange where the popup takes touches, in window pixels.
 */
@Composable
fun VolumePopup(
    audioState: StateFlow<AudioState>,
    overlayState: StateFlow<OverlayState>,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    onRingerTap: (RingerMode) -> Unit,
    onSettingsClick: () -> Unit,
    onTouchChange: (Boolean) -> Unit,
    onExitFinished: () -> Unit,
    onBoundsChange: (Rect) -> Unit,
) {
    val audio by audioState.collectAsState()
    val overlay by overlayState.collectAsState()
    val selectorOpen = overlay == OverlayState.RINGER_SELECTOR
    val visible = selectorOpen || overlay == OverlayState.POPUP
    val entrance = animatePanel(visible, EntranceSpring, EntranceSpring, onExitFinished)
    val selectorProgress =
        animateRingerSelector(selectorOpen, visible, onScreen = visible || entrance != 0f)
    val overscroll = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val currentOnTouchChange by rememberUpdatedState(onTouchChange)

    // Read here and not in the layer block: Compose does not follow what it reads
    // while the view is out of the window.
    val density = LocalDensity.current
    val shiftX = with(density) { EntranceTravel.toPx() } * (1f - entrance)
    val shiftY = overscroll.value
    val maxOverscroll = with(density) { VolumeTokens.MaxOverscroll.toPx() }

    Box(
        modifier = Modifier.size(
            width = WindowWidth,
            height = VolumeTokens.PopupHeight + VerticalReserve * 2,
        ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // The final place and size, not the animated ones: the window is updated only once.
        Box(
            Modifier
                .padding(bottom = VerticalReserve)
                .size(VolumeTokens.PopupWidth, popupHeight(if (selectorOpen) 1f else 0f))
                .onGloballyPositioned { coordinates ->
                    val bounds = coordinates.boundsInWindow()
                    onBoundsChange(
                        Rect(
                            bounds.left.roundToInt(),
                            bounds.top.roundToInt(),
                            bounds.right.roundToInt(),
                            bounds.bottom.roundToInt(),
                        ),
                    )
                },
        )
        Surface(
            modifier = Modifier
                .padding(bottom = VerticalReserve)
                .size(VolumeTokens.PopupWidth, popupHeight(selectorProgress))
                .graphicsLayer(translationX = shiftX, translationY = shiftY)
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
                },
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
                    onOverscroll = { excess ->
                        scope.launch {
                            if (excess == 0f) {
                                overscroll.animateTo(0f, OverscrollSpring)
                            } else {
                                overscroll.snapTo(overscrollOffset(excess, maxOverscroll))
                            }
                        }
                    },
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

private fun popupHeight(selectorProgress: Float) =
    VolumeTokens.PopupHeight + VolumeTokens.ButtonPitch * selectorProgress
