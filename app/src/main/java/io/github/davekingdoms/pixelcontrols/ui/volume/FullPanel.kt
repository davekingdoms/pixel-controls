package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.overlay.OverlayState
import io.github.davekingdoms.pixelcontrols.ui.theme.LocalVolumeColors
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.AudioState
import io.github.davekingdoms.pixelcontrols.volume.OutputDevice
import io.github.davekingdoms.pixelcontrols.volume.StreamState
import io.github.davekingdoms.pixelcontrols.volume.VolumeStream
import kotlinx.coroutines.flow.StateFlow

// "Fast out linear in" and "fast out slow in" of Material Components.
private val EnterSpec = tween<Float>(150, easing = CubicBezierEasing(0.4f, 0f, 1f, 1f))
private val ExitSpec = tween<Float>(150, easing = CubicBezierEasing(0.4f, 0f, 0.2f, 1f))

/** The label is 8 dp from the track, which is thinner than the handle. */
private val LabelGap = 8.dp - (VolumeTokens.HandleLength - VolumeTokens.TrackThickness) / 2

/**
 * The full panel (M6, DESIGN.md §1.C.1): a sheet at the bottom of a darkened
 * screen, with one slider for each stream, the audio output and three buttons.
 *
 * @param onDismiss "Done", or a touch outside the sheet.
 * @param onExitFinished the sheet and the scrim are no longer visible.
 */
@Composable
fun FullPanel(
    audioState: StateFlow<AudioState>,
    overlayState: StateFlow<OverlayState>,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    onOutputClick: () -> Unit,
    onSettingsClick: () -> Unit,
    onAppClick: () -> Unit,
    onDismiss: () -> Unit,
    onExitFinished: () -> Unit,
) {
    val audio by audioState.collectAsState()
    val overlay by overlayState.collectAsState()
    val entrance = animatePanel(
        visible = overlay == OverlayState.FULL_PANEL,
        enterSpec = EnterSpec,
        exitSpec = ExitSpec,
        onExitFinished = onExitFinished,
    )

    BoxWithConstraints(
        modifier = Modifier.fillMaxSize().graphicsLayer(alpha = entrance),
        contentAlignment = Alignment.BottomCenter,
    ) {
        val travel = with(LocalDensity.current) {
            (maxHeight * VolumeTokens.SheetTravelFraction).toPx()
        }
        Box(
            Modifier
                .fillMaxSize()
                .background(LocalVolumeColors.current.scrim)
                .pointerInput(onDismiss) { detectTapGestures { onDismiss() } },
        )
        Surface(
            modifier = Modifier
                .width(minOf(maxWidth - VolumeTokens.SheetPadding * 2, VolumeTokens.SheetMaxWidth))
                .graphicsLayer(translationY = travel * (1f - entrance)),
            shape = RoundedCornerShape(
                topStart = VolumeTokens.SheetCorner,
                topEnd = VolumeTokens.SheetCorner,
            ),
            color = LocalVolumeColors.current.container,
            contentColor = MaterialTheme.colorScheme.onSurface,
            shadowElevation = VolumeTokens.Elevation,
        ) {
            Column(
                Modifier
                    .windowInsetsPadding(WindowInsets.navigationBars)
                    .padding(VolumeTokens.SheetPadding),
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(VolumeTokens.ColumnGap)) {
                    StreamList(
                        audio = audio,
                        maxHeight = this@BoxWithConstraints.maxHeight *
                            VolumeTokens.SheetListMaxFraction,
                        onVolumeChange = onVolumeChange,
                        modifier = Modifier.weight(1f),
                    )
                    OutputRow(audio.output, onOutputClick, Modifier.weight(1f))
                }
                Spacer(Modifier.height(VolumeTokens.SheetFooterGap))
                Footer(onSettingsClick, onAppClick, onDismiss)
            }
        }
    }
}

@Composable
private fun StreamList(
    audio: AudioState,
    maxHeight: Dp,
    onVolumeChange: (VolumeStream, Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier.heightIn(max = maxHeight).verticalScroll(rememberScrollState())) {
        StreamRow(VolumeStream.MEDIA, audio, onVolumeChange)
        // The keys move the call volume only during a call.
        if (audio.activeStream == VolumeStream.CALL) {
            StreamRow(VolumeStream.CALL, audio, onVolumeChange)
        }
        StreamRow(VolumeStream.NOTIFICATION, audio, onVolumeChange)
        StreamRow(VolumeStream.ALARM, audio, onVolumeChange)
    }
}

@Composable
private fun StreamRow(
    stream: VolumeStream,
    audio: AudioState,
    onVolumeChange: (VolumeStream, Int) -> Unit,
) {
    val state: StreamState = audio.streams.getValue(stream)
    Column(Modifier.heightIn(min = VolumeTokens.SheetRowPitch)) {
        Text(stringResource(stream.label), style = MaterialTheme.typography.bodyLarge)
        Spacer(Modifier.height(LabelGap))
        VolumeSlider(
            stream = stream,
            state = state,
            onVolumeChange = onVolumeChange,
            modifier = Modifier.fillMaxWidth().height(VolumeTokens.HandleLength),
            orientation = Orientation.Horizontal,
        )
    }
}

/** Where the media are played; the whole row opens the chooser of the system (S3). */
@Composable
private fun OutputRow(output: OutputDevice, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.clickable(role = Role.Button, onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.media_playing_on),
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                text = output.name ?: stringResource(output.kind.label),
                style = MaterialTheme.typography.bodyLarge,
            )
        }
        Icon(
            painter = painterResource(output.kind.icon),
            contentDescription = null,
            modifier = Modifier.size(VolumeTokens.IconSize),
            tint = MaterialTheme.colorScheme.primary,
        )
    }
}

@Composable
private fun Footer(onSettingsClick: () -> Unit, onAppClick: () -> Unit, onDismiss: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().height(VolumeTokens.SheetFooterHeight),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SecondaryButton(stringResource(R.string.panel_settings), onSettingsClick)
        SecondaryButton(stringResource(R.string.app_name), onAppClick)
        Spacer(Modifier.weight(1f))
        Button(
            onClick = onDismiss,
            modifier = Modifier.height(VolumeTokens.SheetButtonHeight),
            contentPadding = ButtonPadding,
        ) {
            Text(stringResource(R.string.panel_done), maxLines = 1)
        }
    }
}

@Composable
private fun SecondaryButton(text: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.height(VolumeTokens.SheetButtonHeight),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = MaterialTheme.colorScheme.onSurface,
        ),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary),
        contentPadding = ButtonPadding,
    ) {
        Text(text, maxLines = 1)
    }
}

private val ButtonPadding = PaddingValues(horizontal = 16.dp)
