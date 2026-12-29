package io.github.davekingdoms.pixelcontrols.ui.config

import java.time.Instant
import java.time.ZoneId

internal enum class EventDay {
    TODAY,
    YESTERDAY,
    OTHER,
    ;

    companion object {
        /** By the calendar, not by 24 hours: 23:47 is "yesterday" already at 00:10. */
        fun of(eventMs: Long, nowMs: Long, zone: ZoneId): EventDay {
            val today = Instant.ofEpochMilli(nowMs).atZone(zone).toLocalDate()
            return when (Instant.ofEpochMilli(eventMs).atZone(zone).toLocalDate()) {
                today -> TODAY
                today.minusDays(1) -> YESTERDAY
                else -> OTHER
            }
        }
    }
}
