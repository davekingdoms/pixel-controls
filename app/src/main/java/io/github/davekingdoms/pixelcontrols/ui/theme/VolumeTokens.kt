package io.github.davekingdoms.pixelcontrols.ui.theme

import androidx.compose.ui.unit.dp

/** Measures of the volume panel. Sources and rationale in DESIGN.md §1.C.1. */
object VolumeTokens {
    // Popup
    val PopupWidth = 60.dp
    val PopupHeight = 374.dp
    val PopupCorner = 30.dp
    val PopupPadding = 10.dp
    val ComponentSpacing = 10.dp
    val ScreenEdgeMargin = 8.dp
    val FloatingSliderSpacing = 8.dp
    val Elevation = 3.dp

    // Buttons and icons
    val ButtonSize = 40.dp
    val IconSize = 24.dp
    val RingerUnselectedCorner = 12.dp

    /** Distance between two stacked buttons; also the height of their touch area. */
    val ButtonPitch = ButtonSize + ComponentSpacing

    // Slider
    val SliderLength = 254.dp
    val TrackThickness = 40.dp
    val TrackOuterCorner = 12.dp
    val TrackInnerCorner = 2.dp
    val HandleLength = 52.dp
    val HandleThickness = 4.dp
    val HandlePressedThickness = 2.dp
    val HandleGap = 6.dp
    val IconInset = 8.dp

    /** How far the popup follows a finger past the ends of the slider. */
    val MaxOverscroll = 56.dp

    // Full panel
    val SheetMaxWidth = 800.dp
    val SheetCorner = 48.dp
    val SheetPadding = 24.dp
    val SheetRowPitch = 84.dp
    val ColumnGap = 24.dp
    val SheetButtonHeight = 36.dp
    val SheetFooterHeight = 48.dp
    val SheetFooterGap = 16.dp
    const val SheetListMaxFraction = 0.6f

    /** Part of the screen height that the sheet travels when it opens. */
    const val SheetTravelFraction = 0.2f

    const val ScrimAlphaDark = 0.6f
    const val ScrimAlphaLight = 0.4f
}
