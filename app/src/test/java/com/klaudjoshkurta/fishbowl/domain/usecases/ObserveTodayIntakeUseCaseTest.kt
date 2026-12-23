package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.HOUR_MS
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.utcDay
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeUserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeWaterRepository
import com.klaudjoshkurta.fishbowl.domain.model.DailyIntake
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ObserveTodayIntakeUseCaseTest {

    private val day = 20_000L
    private val today = utcDay(day)
    private val water = FakeWaterRepository(
        listOf(
            WaterEntry(id = 1, amountMl = 400, timestampMillis = today.startMillis - HOUR_MS), // yesterday
            WaterEntry(id = 2, amountMl = 250, timestampMillis = today.startMillis + 8 * HOUR_MS),
            WaterEntry(id = 3, amountMl = 500, timestampMillis = today.startMillis + 12 * HOUR_MS),
        )
    )
    private val prefs = FakeUserPreferencesRepository(UserProfile(dailyGoalMl = 1500))
    private val days = FakeDayBoundaryRepository(today)
    private val useCase = ObserveTodayIntakeUseCase(water, prefs, days)

    @Test
    fun sumsOnlyTodaysEntriesAgainstTheGoal() = runTest(UnconfinedTestDispatcher()) {
        val emitted = mutableListOf<DailyIntake>()
        val job = useCase().onEach { emitted += it }.launchIn(this)

        val intake = emitted.last()
        assertEquals(750, intake.totalMl)
        assertEquals(1500, intake.goalMl)
        assertEquals(listOf(3L, 2L), intake.entries.map { it.id })
        assertEquals(today.startMillis, intake.dayStartMillis)
        job.cancel()
    }

    @Test
    fun rollsOverToTheNewDayAtMidnight() = runTest(UnconfinedTestDispatcher()) {
        val emitted = mutableListOf<DailyIntake>()
        val job = useCase().onEach { emitted += it }.launchIn(this)
        assertEquals(750, emitted.last().totalMl)

        days.advanceToNextDay()
        val tomorrow = utcDay(day + 1)
        assertEquals(0, emitted.last().totalMl)
        assertEquals(tomorrow.startMillis, emitted.last().dayStartMillis)

        // New drinks land in the new day's range and are picked up without resubscribing.
        AddWaterEntryUseCase(water)(amountMl = 300, timestampMillis = tomorrow.startMillis + HOUR_MS)
        assertEquals(300, emitted.last().totalMl)
        assertTrue(emitted.last().entries.all { it.timestampMillis in tomorrow })
        job.cancel()
    }

    @Test
    fun followsAClockMovedBackToAnEarlierDay() = runTest(UnconfinedTestDispatcher()) {
        val emitted = mutableListOf<DailyIntake>()
        val job = useCase().onEach { emitted += it }.launchIn(this)

        days.current.value = utcDay(day - 1)
        assertEquals(400, emitted.last().totalMl)
        job.cancel()
    }

    @Test
    fun followsGoalChanges() = runTest(UnconfinedTestDispatcher()) {
        val emitted = mutableListOf<DailyIntake>()
        val job = useCase().onEach { emitted += it }.launchIn(this)

        UpdateDailyGoalUseCase(prefs)(700)
        assertEquals(700, emitted.last().goalMl)
        assertTrue(emitted.last().isGoalReached)
        job.cancel()
    }
}
