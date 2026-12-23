package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.HOUR_MS
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.UTC
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.utcDay
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeUserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeWaterRepository
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveStreakUseCaseTest {

    private val today = 20_000L
    private val goal = 2000

    private fun drink(day: Long, amountMl: Int, hour: Int = 9) =
        WaterEntry(amountMl = amountMl, timestampMillis = utcDay(day).startMillis + hour * HOUR_MS)

    private fun streak(vararg entries: WaterEntry) =
        ObserveStreakUseCase.currentStreak(entries.toList(), goal, utcDay(today).startMillis, UTC)

    @Test
    fun noHistoryMeansNoStreak() {
        assertEquals(0, streak())
    }

    @Test
    fun countsConsecutiveDaysIncludingToday() {
        assertEquals(
            3,
            streak(drink(today, 2000), drink(today - 1, 1500), drink(today - 1, 600, hour = 18), drink(today - 2, 2500)),
        )
    }

    @Test
    fun todayInProgressDoesNotBreakTheStreak() {
        assertEquals(2, streak(drink(today, 500), drink(today - 1, 2000), drink(today - 2, 2000)))
    }

    @Test
    fun aMissedDayEndsTheStreak() {
        assertEquals(1, streak(drink(today, 2000), drink(today - 2, 2000), drink(today - 3, 2000)))
        assertEquals(0, streak(drink(today - 2, 2000)))
    }

    @Test
    fun updatesWhenTheDayOrEntriesChange() = runTest(UnconfinedTestDispatcher()) {
        val water = FakeWaterRepository(listOf(drink(today - 1, 2000), drink(today - 2, 2000)))
        val days = FakeDayBoundaryRepository(utcDay(today))
        val useCase = ObserveStreakUseCase(water, FakeUserPreferencesRepository(UserProfile(dailyGoalMl = goal)), days)
        val emitted = mutableListOf<Int>()
        val job = useCase().onEach { emitted += it }.launchIn(this)
        assertEquals(2, emitted.last())

        AddWaterEntryUseCase(water)(amountMl = 2000, timestampMillis = utcDay(today).startMillis + HOUR_MS)
        assertEquals(3, emitted.last())

        // Two days later with nothing logged in between, the streak is gone.
        days.advanceToNextDay()
        days.advanceToNextDay()
        assertEquals(0, emitted.last())
        job.cancel()
    }
}
