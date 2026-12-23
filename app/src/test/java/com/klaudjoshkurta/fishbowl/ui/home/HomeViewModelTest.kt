package com.klaudjoshkurta.fishbowl.ui.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeUserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeWaterRepository
import com.klaudjoshkurta.fishbowl.domain.model.DayRange
import com.klaudjoshkurta.fishbowl.domain.usecases.AddWaterEntryUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveTodayIntakeUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.ObserveUserProfileUseCase
import com.klaudjoshkurta.fishbowl.domain.usecases.UpdateSelectedFishUseCase
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HomeViewModelTest {
    private val water = FakeWaterRepository()
    private val profile = FakeUserPreferencesRepository()
    private val days = FakeDayBoundaryRepository(DayRange(0, Long.MAX_VALUE))
    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun customAmountClosesSheetWhileAwayAndCelebratesOnceOnReturn() = runTest(dispatcher) {
        val home = HomeViewModel(
            SavedStateHandle(), ObserveTodayIntakeUseCase(water, profile, days),
            ObserveUserProfileUseCase(profile), AddWaterEntryUseCase(water),
            UpdateSelectedFishUseCase(profile), backgroundScope,
        )
        try {
            val screen = backgroundScope.launch { home.uiState.collect() }
            runCurrent()
            home.showAddSheet(true)
            screen.cancel()
            advanceTimeBy(6_000)
            assertTrue(home.addSheetVisible.value)

            home.addCustomAmount(2_000)
            assertFalse(home.addSheetVisible.value)
            runCurrent()
            assertEquals(2_000, water.entries.value.single().amountMl)

            backgroundScope.launch { home.uiState.collect() }
            runCurrent()
            assertEquals(2_000, home.uiState.value.waterMl)
            assertTrue(home.celebrateGoal.value)
            home.onCelebrationStarted()
            profile.updateName("Fishbowl")
            runCurrent()
            assertFalse(home.celebrateGoal.value)
        } finally {
            home.viewModelScope.cancel()
        }
    }

    @Test
    fun restoredPickerStaysOpenUntilDismissedWithoutWritingADrink() = runTest(dispatcher) {
        val home = HomeViewModel(
            SavedStateHandle(mapOf("show_add_sheet" to true)), ObserveTodayIntakeUseCase(water, profile, days),
            ObserveUserProfileUseCase(profile), AddWaterEntryUseCase(water),
            UpdateSelectedFishUseCase(profile), backgroundScope,
        )
        try {
            assertTrue(home.addSheetVisible.value)
            home.addCustomAmount(0)
            assertTrue(home.addSheetVisible.value)
            home.showAddSheet(false)
            runCurrent()
            assertFalse(home.addSheetVisible.value)
            assertTrue(water.entries.value.isEmpty())
        } finally {
            home.viewModelScope.cancel()
        }
    }
}
