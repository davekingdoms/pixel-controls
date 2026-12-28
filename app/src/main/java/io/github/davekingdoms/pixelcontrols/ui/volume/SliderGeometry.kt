package io.github.davekingdoms.pixelcontrols.ui.volume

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
}
