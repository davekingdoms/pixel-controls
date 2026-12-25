package io.github.davekingdoms.pixelcontrols.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.colorResource

/** Colors of the volume panel that are not Material 3 roles. */
@Immutable
data class VolumeColors(
    /** Popup, extra pills and full panel sheet: primary tone 20 (dark) or 95 (light). */
    val container: Color,
    /** Layer that dims the screen behind the full panel. */
    val scrim: Color,
)

val LocalVolumeColors = staticCompositionLocalOf<VolumeColors> {
    error("VolumeColors not provided: wrap the content in PixelControlsTheme")
}

/**
 * Theme shared by the overlay panels and the configuration app.
 *
 * With [dynamicColor] the colors come from the system palettes (M8); otherwise
 * from the static palette in Color.kt.
 */
@Composable
fun PixelControlsTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val colorScheme = when {
        dynamicColor && darkTheme -> dynamicDarkColorScheme(context)
        dynamicColor -> dynamicLightColorScheme(context)
        darkTheme -> FallbackDarkColorScheme
        else -> FallbackLightColorScheme
    }
    val container = when {
        dynamicColor && darkTheme -> colorResource(android.R.color.system_accent1_800)
        dynamicColor -> colorResource(android.R.color.system_accent1_50)
        darkTheme -> FallbackVolumeContainerDark
        else -> FallbackVolumeContainerLight
    }
    val scrimAlpha = if (darkTheme) VolumeTokens.ScrimAlphaDark else VolumeTokens.ScrimAlphaLight

    CompositionLocalProvider(
        LocalVolumeColors provides VolumeColors(
            container = container,
            scrim = Color.Black.copy(alpha = scrimAlpha),
        ),
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PixelControlsTypography,
            content = content,
        )
    }
}
