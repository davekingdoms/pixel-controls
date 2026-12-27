package io.github.davekingdoms.pixelcontrols.system

import android.content.Context
import io.github.davekingdoms.pixelcontrols.log.Logger

/**
 * Samples of the system palettes. They tell whether HyperOS derives them from
 * the wallpaper: if they never change, dynamic color is not usable (DESIGN.md §1.C.1).
 */
object SystemPalette {
    private val samples = listOf(
        "accent1_200" to android.R.color.system_accent1_200,
        "accent1_800" to android.R.color.system_accent1_800,
        "neutral2_900" to android.R.color.system_neutral2_900,
    )

    /** Palette name and color as #RRGGBB. */
    fun read(context: Context): List<Pair<String, String>> = samples.map { (name, id) ->
        name to "#%06X".format(context.getColor(id) and 0xFFFFFF)
    }

    fun log(context: Context) {
        Logger.i { "palette " + read(context).joinToString { (name, hex) -> "$name=$hex" } }
    }
}
