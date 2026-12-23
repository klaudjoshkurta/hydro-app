package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.HOUR_MS
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeDayBoundaryRepository.Companion.utcDay
import com.klaudjoshkurta.fishbowl.domain.fakes.FakeWaterRepository
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test

class WaterEntryUseCasesTest {

    private val today = utcDay(20_000L)
    private val glass = WaterEntry(id = 1, amountMl = 250, timestampMillis = today.startMillis + HOUR_MS, container = DrinkContainer.GLASS)
    private val custom = WaterEntry(id = 2, amountMl = 330, timestampMillis = today.startMillis + 2 * HOUR_MS)
    private val water = FakeWaterRepository(listOf(glass, custom))

    @Test
    fun addKeepsTheContainer() = runTest {
        AddWaterEntryUseCase(water)(amountMl = 500, container = DrinkContainer.BOTTLE, timestampMillis = 42L)

        val added = water.entries.value.last()
        assertEquals(500, added.amountMl)
        assertEquals(DrinkContainer.BOTTLE, added.container)
        assertEquals(42L, added.timestampMillis)
    }

    @Test
    fun addRejectsEmptyAmounts() = runTest {
        assertThrows(IllegalArgumentException::class.java) {
            kotlinx.coroutines.runBlocking { AddWaterEntryUseCase(water)(amountMl = 0) }
        }
        assertEquals(2, water.entries.value.size)
    }

    @Test
    fun updateReplacesOnlyTheEditedEntry() = runTest {
        val edited = glass.copy(amountMl = 300, timestampMillis = glass.timestampMillis + HOUR_MS)

        UpdateWaterEntryUseCase(water)(edited)

        assertEquals(listOf(edited, custom), water.entries.value)
    }

    @Test
    fun updateRejectsUnsavedEntriesAndBadAmounts() {
        val update = UpdateWaterEntryUseCase(water)
        listOf(
            glass.copy(id = 0),
            glass.copy(amountMl = 0),
            glass.copy(amountMl = UpdateWaterEntryUseCase.MAX_AMOUNT_ML + 1),
        ).forEach { invalid ->
            assertThrows(IllegalArgumentException::class.java) {
                kotlinx.coroutines.runBlocking { update(invalid) }
            }
        }
        assertEquals(listOf(glass, custom), water.entries.value)
    }

    @Test
    fun deleteRemovesOnlyThatEntry() = runTest {
        DeleteWaterEntryUseCase(water)(glass.id)

        assertEquals(listOf(custom), water.entries.value)
    }

    @Test
    fun resetTodayKeepsOtherDays() = runTest {
        val yesterday = WaterEntry(id = 3, amountMl = 100, timestampMillis = today.startMillis - HOUR_MS)
        water.entries.value = water.entries.value + yesterday

        ResetTodayIntakeUseCase(water, FakeDayBoundaryRepository(today))()

        assertEquals(listOf(yesterday), water.entries.value)
    }
}
