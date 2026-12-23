package com.klaudjoshkurta.fishbowl.domain.repository

import com.klaudjoshkurta.fishbowl.domain.model.DayRange
import kotlinx.coroutines.flow.Flow
import java.util.TimeZone

interface DayBoundaryRepository {
    /** The current local day, now. */
    fun today(): DayRange

    /** The current time zone, for grouping entries by local day. */
    fun timeZone(): TimeZone

    /**
     * Emits the current local day immediately, then again whenever it changes: at midnight,
     * and when the user changes the clock, date or time zone.
     */
    fun observeToday(): Flow<DayRange>
}
