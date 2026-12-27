package io.github.davekingdoms.pixelcontrols.ui.volume

import android.graphics.BlendMode
import android.graphics.BlendModeColorFilter
import android.graphics.ColorFilter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.MotionDurationScale
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.airbnb.lottie.LottieProperty
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.rememberLottieAnimatable
import com.airbnb.lottie.compose.rememberLottieComposition
import com.airbnb.lottie.compose.rememberLottieDynamicProperties
import com.airbnb.lottie.compose.rememberLottieDynamicProperty
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.ui.theme.VolumeTokens
import kotlinx.coroutines.flow.first

/**
 * Bottom button of the popup: opens the full panel. It shows the "tune" icon, or
 * the waveform while something plays (M7).
 *
 * @param visible false while the popup is hidden, to stop the animation.
 */
@Composable
fun VolumeSettingsButton(
    isPlaying: Boolean,
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val label = stringResource(R.string.volume_settings)
    Box(
        modifier = modifier
            .size(VolumeTokens.PopupWidth, VolumeTokens.ButtonPitch)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                role = Role.Button,
                onClick = onClick,
            )
            .semantics { contentDescription = label },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(VolumeTokens.ButtonSize)
                .clip(CircleShape)
                .indication(interactionSource, ripple()),
            contentAlignment = Alignment.Center,
        ) {
            TuneOrWaveform(isPlaying, visible)
        }
    }
}

/**
 * Plays the AOSP animations in sequence: bars in, loop while audio plays, bars out.
 * Each part ends before the next one starts, as in Android 17.
 */
@Composable
private fun TuneOrWaveform(isPlaying: Boolean, visible: Boolean) {
    val barsIn by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.audio_bars_in))
    val barsLoop by rememberLottieComposition(
        LottieCompositionSpec.RawRes(R.raw.audio_bars_playing),
    )
    val barsOut by rememberLottieComposition(LottieCompositionSpec.RawRes(R.raw.audio_bars_out))
    val animation = rememberLottieAnimatable()
    val playing by rememberUpdatedState(isPlaying)
    var showBars by remember { mutableStateOf(false) }

    LaunchedEffect(visible, barsIn, barsLoop, barsOut) {
        showBars = false
        val loaded = barsIn != null && barsLoop != null && barsOut != null
        if (!visible || !loaded) return@LaunchedEffect

        while (true) {
            snapshotFlow { playing }.first { it }
            if (coroutineContext[MotionDurationScale]?.scaleFactor == 0f) {
                // Animations are off in the system settings: still bars.
                animation.snapTo(barsLoop, 0f)
                showBars = true
                snapshotFlow { playing }.first { !it }
            } else {
                animation.snapTo(barsIn, 0f)
                showBars = true
                animation.animate(barsIn, iterations = 1)
                while (playing) animation.animate(barsLoop, iterations = 1)
                animation.animate(barsOut, iterations = 1)
            }
            showBars = false
        }
    }

    val tint = MaterialTheme.colorScheme.primary
    if (showBars) {
        val filter = remember<ColorFilter>(tint) {
            BlendModeColorFilter(tint.toArgb(), BlendMode.SRC_ATOP)
        }
        LottieAnimation(
            composition = animation.composition,
            progress = { animation.progress },
            modifier = Modifier.size(VolumeTokens.IconSize),
            dynamicProperties = rememberLottieDynamicProperties(
                rememberLottieDynamicProperty(LottieProperty.COLOR_FILTER, filter, "**"),
            ),
        )
    } else {
        Icon(painterResource(R.drawable.ic_tune), contentDescription = null, tint = tint)
    }
}
