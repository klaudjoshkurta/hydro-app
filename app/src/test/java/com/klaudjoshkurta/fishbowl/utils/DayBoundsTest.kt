package com.klaudjoshkurta.fishbowl.utils

import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class DayBoundsTest {

    private val berlin = TimeZone.getTimeZone("Europe/Berlin")

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int = 0) =
        Calendar.getInstance(berlin).apply {
            clear()
            set(year, month, day, hour, minute)
        }.timeInMillis

    @Test
    fun rangeCoversTheLocalDay() {
        val range = dayRangeAt(millis(2026, Calendar.MARCH, 10, 15), berlin)
        assertEquals(millis(2026, Calendar.MARCH, 10, 0), range.startMillis)
        assertEquals(millis(2026, Calendar.MARCH, 11, 0), range.endMillis)
    }

    @Test
    fun daylightSavingDayIsShorter() {
        // Clocks go forward on the last Sunday of March 2026.
        val range = dayRangeAt(millis(2026, Calendar.MARCH, 29, 12), berlin)
        assertEquals(23 * 3_600_000L, range.endMillis - range.startMillis)
    }

    @Test
    fun dayKeysAreConsecutiveAcrossDaylightSaving() {
        val saturday = localDayKey(millis(2026, Calendar.MARCH, 28, 23, 59), berlin)
        val sunday = localDayKey(millis(2026, Calendar.MARCH, 29, 0, 1), berlin)
        val sundayNight = localDayKey(millis(2026, Calendar.MARCH, 29, 23, 59), berlin)
        val monday = localDayKey(millis(2026, Calendar.MARCH, 30, 0, 1), berlin)
        assertEquals(saturday + 1, sunday)
        assertEquals(sunday, sundayNight)
        assertEquals(sunday + 1, monday)
    }
}
