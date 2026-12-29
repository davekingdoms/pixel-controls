package io.github.davekingdoms.pixelcontrols.ui.config

import java.time.LocalDateTime
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class EventDayTest {
    private val rome = ZoneId.of("Europe/Rome")

    private fun at(text: String) = LocalDateTime.parse(text).atZone(rome).toInstant().toEpochMilli()

    @Test
    fun `the day changes at midnight, not after 24 hours`() {
        val now = at("2026-12-29T00:10")
        assertEquals(EventDay.TODAY, EventDay.of(at("2026-12-29T00:00"), now, rome))
        assertEquals(EventDay.YESTERDAY, EventDay.of(at("2026-12-28T23:47"), now, rome))
        assertEquals(EventDay.YESTERDAY, EventDay.of(at("2026-12-28T00:00"), now, rome))
        assertEquals(EventDay.OTHER, EventDay.of(at("2026-12-27T23:59"), now, rome))
    }

    @Test
    fun `a clock moved back does not make an event of yesterday`() {
        assertEquals(EventDay.OTHER, EventDay.of(at("2026-12-30T08:00"), at("2026-12-29T09:00"), rome))
    }
}
