package com.klaudjoshkurta.fishbowl.ui.history

import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.Instant
import java.time.LocalDate
import java.util.Locale
import java.util.TimeZone

class HistoryRenderingTest {
    @Test
    fun monthKeysSpanYearsAndRespectLocalWeekStarts() {
        val leapDay = LocalDate.of(2024, 2, 29).toEpochDay()
        val us = HistoryCalendar(Locale.US)
        val uk = HistoryCalendar(Locale.UK)
        val key = us.key(leapDay)
        assertEquals(2, key - us.key(LocalDate.of(2023, 12, 31).toEpochDay()))
        assertEquals(leapDay, us.month(key).end)
        assertEquals(leapDay + 1, us.month(key + 1).start)
        assertEquals(4, us.month(key).offset)
        assertEquals(3, uk.month(key).offset)
        assertEquals(us.weekdays.drop(1) + us.weekdays.first(), uk.weekdays)
    }

    @Test
    fun repeatedHourPreservesQueryOrderAndLocalTotals() {
        val zone = TimeZone.getTimeZone("America/New_York")
        val latest = Instant.parse("2025-11-02T06:30:00Z").toEpochMilli()
        val day = LocalDate.of(2025, 11, 2).toEpochDay()
        val entries = listOf(
            WaterEntry(4, 100, latest),
            WaterEntry(3, 150, latest),
            WaterEntry(2, 250, latest - 3_600_000),
            WaterEntry(1, 200, latest - 10_800_000),
        )
        val state = buildHistory(entries, latest, zone)
        assertEquals(day - 1, state.firstDay)
        assertEquals(mapOf(day to 500, day - 1 to 200), state.totals)
        assertEquals(listOf(4L, 3L, 2L), state.history.getValue(day).map { it.id })
    }

    @Test
    fun emptyHistoryStillShowsCurrentMonth() {
        val state = buildHistory(emptyList(), 0, TimeZone.getTimeZone("UTC"))
        assertEquals(state.today, state.firstDay)
        assertEquals(emptyMap<Long, Int>(), state.totals)
    }
}
