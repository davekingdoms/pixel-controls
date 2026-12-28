package io.github.davekingdoms.pixelcontrols.ui.volume

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import io.github.davekingdoms.pixelcontrols.R
import io.github.davekingdoms.pixelcontrols.volume.OutputKind
import io.github.davekingdoms.pixelcontrols.volume.VolumeStream

@get:StringRes
val VolumeStream.label: Int
    get() = when (this) {
        VolumeStream.MEDIA -> R.string.stream_media
        VolumeStream.CALL -> R.string.stream_call
        VolumeStream.RING -> R.string.stream_ring
        VolumeStream.NOTIFICATION -> R.string.stream_notification
        VolumeStream.ALARM -> R.string.stream_alarm
    }

/** The barred variant when nothing is heard. */
@DrawableRes
fun VolumeStream.icon(silent: Boolean): Int = when (this) {
    VolumeStream.MEDIA -> if (silent) R.drawable.ic_music_off else R.drawable.ic_music_note
    VolumeStream.CALL -> if (silent) R.drawable.ic_phone_disabled else R.drawable.ic_call
    VolumeStream.RING, VolumeStream.NOTIFICATION ->
        if (silent) R.drawable.ic_notifications_off else R.drawable.ic_notifications
    VolumeStream.ALARM -> if (silent) R.drawable.ic_alarm_off else R.drawable.ic_alarm
}

/** Used when the device has no name of its own. */
@get:StringRes
val OutputKind.label: Int
    get() = when (this) {
        OutputKind.TABLET -> R.string.output_this_tablet
        OutputKind.WIRED -> R.string.output_wired
        OutputKind.BLUETOOTH -> R.string.output_bluetooth
    }

@get:DrawableRes
val OutputKind.icon: Int
    get() = when (this) {
        OutputKind.TABLET -> R.drawable.ic_tablet
        OutputKind.WIRED -> R.drawable.ic_headphones
        OutputKind.BLUETOOTH -> R.drawable.ic_bluetooth
    }
