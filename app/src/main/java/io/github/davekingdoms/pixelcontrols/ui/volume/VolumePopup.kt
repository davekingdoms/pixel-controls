package io.github.davekingdoms.pixelcontrols.ui.volume

import android.graphics.Rect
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import io.github.davekingdoms.pixelcontrols.overlay.OverlayState
import io.github.davekingdoms.pixelcontrols.ui.theme.LocalVolumeColors
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.AudioState
import io.github.davekingdoms.pixelcontrols.volume.RingerMode
import io.github.davekingdoms.pixelcontrols.volume.VolumeStream
import kotlin.math.roundToInt
import kotlinx.coroutines.flow.StateFlow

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
 */
private val VerticalReserve = VolumeTokens.ButtonPitch + VolumeTokens.ScreenEdgeMargin

/**
 * The volume popup (DESIGN.md §1.C.1): ringer button, slider of the active stream,
 * button of the full panel. The container grows upwards when the ringer selector
 * opens, while everything else stays still.
 *
 * @param onBoundsChange where the popup takes touches, in window pixels.
 */
@Composable
fun VolumePopup(
    audioState: StateFlow<AudioState>,
    overlayState: StateFlow<OverlayState>,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    onRingerTap: (RingerMode) -> Unit,
    onSettingsClick: () -> Unit,
    onBoundsChange: (Rect) -> Unit,
) {
    val audio by audioState.collectAsState()
    val overlay by overlayState.collectAsState()
    val selectorOpen = overlay == OverlayState.RINGER_SELECTOR
    val visible = selectorOpen || overlay == OverlayState.POPUP
    val selectorProgress = animateRingerSelector(selectorOpen, visible)

    Box(
        modifier = Modifier.size(
            width = VolumeTokens.PopupWidth + VolumeTokens.ScreenEdgeMargin * 2,
            height = VolumeTokens.PopupHeight + VerticalReserve * 2,
        ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        // The final size, not the animated one: the window is updated only once.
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
                .size(VolumeTokens.PopupWidth, popupHeight(selectorProgress)),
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
