package io.github.davekingdoms.pixelcontrols.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Static fallback palette, used when the system does not derive its palette from
// the wallpaper (DESIGN.md §1.C.1). Generated with material-color-utilities 0.4.0:
// SchemeTonalSpot, 2025 spec, source #9DCFD8 (the teal of the reference screenshots).

internal val FallbackDarkColorScheme = darkColorScheme(
    primary = Color(0xFF9DCFD8),
    onPrimary = Color(0xFF0E474F),
    primaryContainer = Color(0xFF265961),
    onPrimaryContainer = Color(0xFFB9ECF5),
    inversePrimary = Color(0xFF34666E),
    secondary = Color(0xFFB1CBD0),
    onSecondary = Color(0xFF2C4448),
    secondaryContainer = Color(0xFF273F43),
    onSecondaryContainer = Color(0xFFAAC4C9),
    tertiary = Color(0xFFD4E7FF),
    onTertiary = Color(0xFF365675),
    tertiaryContainer = Color(0xFFBADAFF),
    onTertiaryContainer = Color(0xFF2D4D6C),
    background = Color(0xFF0A0F10),
    onBackground = Color(0xFFDDE7E9),
    surface = Color(0xFF0A0F10),
    onSurface = Color(0xFFDDE7E9),
    surfaceVariant = Color(0xFF1E2729),
    onSurfaceVariant = Color(0xFFA2ADAF),
    surfaceTint = Color(0xFF9DCFD8),
    inverseSurface = Color(0xFFF6FAFB),
    inverseOnSurface = Color(0xFF515657),
    error = Color(0xFFFA746F),
    onError = Color(0xFF490006),
    errorContainer = Color(0xFF871F21),
    onErrorContainer = Color(0xFFFF9993),
    outline = Color(0xFF6D7779),
    outlineVariant = Color(0xFF404A4C),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF242E30),
    surfaceDim = Color(0xFF0A0F10),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF0E1416),
    surfaceContainer = Color(0xFF131B1C),
    surfaceContainerHigh = Color(0xFF192122),
    surfaceContainerHighest = Color(0xFF1E2729),
)

internal val FallbackLightColorScheme = lightColorScheme(
    primary = Color(0xFF1C6873),
    onPrimary = Color(0xFFECFCFF),
    primaryContainer = Color(0xFFA9EEFA),
    onPrimaryContainer = Color(0xFF015B65),
    inversePrimary = Color(0xFFACF1FD),
    secondary = Color(0xFF4B6367),
    onSecondary = Color(0xFFECFCFF),
    secondaryContainer = Color(0xFFCDE7EC),
    onSecondaryContainer = Color(0xFF3E565A),
    tertiary = Color(0xFF426281),
    onTertiary = Color(0xFFF7F9FF),
    tertiaryContainer = Color(0xFFBADAFF),
    onTertiaryContainer = Color(0xFF2D4D6C),
    background = Color(0xFFF6FAFB),
    onBackground = Color(0xFF2A3436),
    surface = Color(0xFFF6FAFB),
    onSurface = Color(0xFF2A3436),
    surfaceVariant = Color(0xFFDAE4E6),
    onSurfaceVariant = Color(0xFF576163),
    surfaceTint = Color(0xFF1C6873),
    inverseSurface = Color(0xFF0A0F10),
    inverseOnSurface = Color(0xFF999E9E),
    error = Color(0xFFA83836),
    onError = Color(0xFFFFF7F6),
    errorContainer = Color(0xFFFA746F),
    onErrorContainer = Color(0xFF6E0A12),
    outline = Color(0xFF727D7E),
    outlineVariant = Color(0xFFA9B4B6),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF6FAFB),
    surfaceDim = Color(0xFFD1DCDE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFEEF5F6),
    surfaceContainer = Color(0xFFE8EFF1),
    surfaceContainerHigh = Color(0xFFE1EAEB),
    surfaceContainerHighest = Color(0xFFDAE4E6),
)

/** Primary palette, tone 20: the panel container in the dark theme. */
internal val FallbackVolumeContainerDark = Color(0xFF00363D)

/** Primary palette, tone 95: the panel container in the light theme. */
internal val FallbackVolumeContainerLight = Color(0xFFD0F8FF)
