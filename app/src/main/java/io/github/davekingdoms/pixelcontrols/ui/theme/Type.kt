@file:OptIn(ExperimentalTextApi::class)

package io.github.davekingdoms.pixelcontrols.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import io.github.davekingdoms.pixelcontrols.R

private fun googleSansFlex(weight: FontWeight) = Font(
    resId = R.font.google_sans_flex,
    weight = weight,
    variationSettings = FontVariation.Settings(FontVariation.weight(weight.weight)),
)

/**
 * Google Sans Flex (SIL OFL, license in assets/licenses). The bundled file is
 * reduced to the Latin alphabet and to the weight axis, 400 to 700.
 */
val GoogleSansFlex = FontFamily(
    googleSansFlex(FontWeight.Normal),
    googleSansFlex(FontWeight.Medium),
    googleSansFlex(FontWeight.Bold),
)

/** Material 3 type scale with its default sizes, set in Google Sans Flex. */
val PixelControlsTypography = Typography().run {
    copy(
        displayLarge = displayLarge.copy(fontFamily = GoogleSansFlex),
        displayMedium = displayMedium.copy(fontFamily = GoogleSansFlex),
        displaySmall = displaySmall.copy(fontFamily = GoogleSansFlex),
        headlineLarge = headlineLarge.copy(fontFamily = GoogleSansFlex),
        headlineMedium = headlineMedium.copy(fontFamily = GoogleSansFlex),
        headlineSmall = headlineSmall.copy(fontFamily = GoogleSansFlex),
        titleLarge = titleLarge.copy(fontFamily = GoogleSansFlex),
        titleMedium = titleMedium.copy(fontFamily = GoogleSansFlex),
        titleSmall = titleSmall.copy(fontFamily = GoogleSansFlex),
        bodyLarge = bodyLarge.copy(fontFamily = GoogleSansFlex),
        bodyMedium = bodyMedium.copy(fontFamily = GoogleSansFlex),
        bodySmall = bodySmall.copy(fontFamily = GoogleSansFlex),
        labelLarge = labelLarge.copy(fontFamily = GoogleSansFlex),
        labelMedium = labelMedium.copy(fontFamily = GoogleSansFlex),
        labelSmall = labelSmall.copy(fontFamily = GoogleSansFlex),
    )
}
