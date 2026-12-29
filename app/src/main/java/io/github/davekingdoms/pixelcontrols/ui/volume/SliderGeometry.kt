package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.compose.animation.core.CubicBezierEasing
import kotlin.math.abs
import kotlin.math.sign

/**
 * Where the parts of a slider are, in pixels from the end of the maximum: the top
 * of a vertical slider, the right of a horizontal one. From there to the other end: empty track, gap, handle, gap, filled track.
 *
 * @param length the whole slider.
 * @param handleSpace the handle and the two gaps around it.
 */
data class SliderGeometry(val length: Float, val handleSpace: Float) {
    private val trackLength = (length - handleSpace).coerceAtLeast(0f)

    /** Where the empty track ends. */
    fun emptyEnd(fraction: Float): Float = trackLength * (1f - fraction)

    fun handleCenter(fraction: Float): Float = emptyEnd(fraction) + handleSpace / 2

    /** Where the filled track starts. */
    fun fillStart(fraction: Float): Float = emptyEnd(fraction) + handleSpace

    /** The position that puts the handle under a finger at [distance]. */
    fun fractionAt(distance: Float): Float =
        if (trackLength == 0f) {
            0f
        } else {
            (1f - (distance - handleSpace / 2) / trackLength).coerceIn(0f, 1f)
        }

    /**
     * How far a finger at [distance] is past the end where the handle stops:
     * negative past the maximum, positive past [minFraction].
     */
    fun excessAt(distance: Float, minFraction: Float): Float {
        val first = handleCenter(1f)
        val last = handleCenter(minFraction)
        return distance - distance.coerceIn(first, last)
    }
}

/** The popup moves by one third of the excess, and eases towards [max]. */
fun overscrollOffset(excess: Float, max: Float): Float {
    val fraction = (abs(excess) / OVERSCROLL_RATIO / max).coerceAtMost(1f)
    return sign(excess) * max * OverscrollEasing.transform(fraction)
}

private const val OVERSCROLL_RATIO = 3f
private val OverscrollEasing = CubicBezierEasing(0.15f, 0f, 0.2f, 1f)
