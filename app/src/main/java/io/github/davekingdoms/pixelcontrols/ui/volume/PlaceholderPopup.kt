package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import io.github.davekingdoms.pixelcontrols.ui.theme.LocalVolumeColors
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import io.github.davekingdoms.pixelcontrols.volume.AudioState
import kotlinx.coroutines.flow.StateFlow

/**
 * Temporary, read-only popup with the real size and colors, to check the overlay
 * window on the tablet (1.D.3). The designed one replaces it in 1.D.4.
 */
@Composable
fun PlaceholderPopup(audioState: StateFlow<AudioState>) {
    val audio by audioState.collectAsState()
    val stream = audio.streams.getValue(audio.activeStream)
    val fraction = (stream.volume - stream.min).toFloat() / (stream.max - stream.min)

    Surface(
        // Transparent margin: on the right it is the distance from the screen
        // edge, on the other sides it leaves room for the shadow.
        modifier = Modifier.padding(VolumeTokens.ScreenEdgeMargin),
        shape = RoundedCornerShape(VolumeTokens.PopupCorner),
        color = LocalVolumeColors.current.container,
        contentColor = MaterialTheme.colorScheme.onSurface,
        shadowElevation = 3.dp,
    ) {
        Column(
            modifier = Modifier
                .width(VolumeTokens.PopupWidth)
                .height(374.dp)
                .padding(vertical = VolumeTokens.PopupPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("${stream.volume}", Modifier.height(50.dp))
            Box(
                modifier = Modifier
                    .width(VolumeTokens.TrackThickness)
                    .height(VolumeTokens.SliderLength)
                    .background(
                        MaterialTheme.colorScheme.surfaceContainerHighest,
                        RoundedCornerShape(VolumeTokens.TrackOuterCorner),
                    ),
                contentAlignment = Alignment.BottomCenter,
            ) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .fillMaxHeight(fraction)
                        .background(
                            MaterialTheme.colorScheme.primary,
                            RoundedCornerShape(VolumeTokens.TrackOuterCorner),
                        ),
                )
            }
        }
    }
}
