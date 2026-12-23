package com.klaudjoshkurta.fishbowl.utils

import com.klaudjoshkurta.fishbowl.domain.model.DayRange
import java.util.Calendar
import java.util.TimeZone

private const val DAY_MS = 86_400_000L

/** The local calendar day containing [nowMillis], as `[start, end)` in epoch millis. */
fun dayRangeAt(nowMillis: Long, timeZone: TimeZone = TimeZone.getDefault()): DayRange {
    val calendar = Calendar.getInstance(timeZone).apply {
        timeInMillis = nowMillis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    val start = calendar.timeInMillis
    calendar.add(Calendar.DAY_OF_YEAR, 1)
    return DayRange(start, calendar.timeInMillis)
}

/**
 * A stable key for the local calendar day of [millis]: whole days since the epoch as seen on a
 * local wall clock. It doesn't depend on how long a daylight-saving day is.
 */
fun localDayKey(millis: Long, timeZone: TimeZone = TimeZone.getDefault()): Long =
    Math.floorDiv(millis + timeZone.getOffset(millis), DAY_MS)
