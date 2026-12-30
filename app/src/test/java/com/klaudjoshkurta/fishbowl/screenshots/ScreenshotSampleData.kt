package com.klaudjoshkurta.fishbowl.screenshots

import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.ui.history.IntakeEntry
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData
import com.klaudjoshkurta.fishbowl.ui.profile.AvatarColor

/** Attractive, made-up listing data. Lives only in the test source set. */
internal object ScreenshotSampleData {
    const val name = PreviewData.name
    const val goalMl = PreviewData.goalMl
    const val intakeMl = PreviewData.intakeMl
    const val streakDays = 18
    const val avatarSeed = "Fishbowl"
    val avatarColor = AvatarColor.Sky

    // July 18, 2025, matching the in-app History preview day key.
    const val historyToday = 20287L
    private const val DAY_MS = 86_400_000L

    val todayDrinks: List<IntakeEntry> = listOf(
        IntakeEntry(250, DrinkContainer.GLASS, historyToday * DAY_MS + 8 * 3_600_000L, id = 1),
        IntakeEntry(500, DrinkContainer.BOTTLE, historyToday * DAY_MS + 11 * 3_600_000L, id = 2),
        IntakeEntry(350, DrinkContainer.MUG, historyToday * DAY_MS + 14 * 3_600_000L, id = 3),
        IntakeEntry(250, DrinkContainer.GLASS, historyToday * DAY_MS + 17 * 3_600_000L, id = 4),
    )

    private val sampleDays = listOf(
        listOf(DrinkContainer.GLASS, DrinkContainer.BOTTLE, DrinkContainer.MUG, DrinkContainer.TUMBLER, DrinkContainer.CUP, DrinkContainer.CUP),
        listOf(DrinkContainer.MUG, DrinkContainer.CUP, DrinkContainer.BOTTLE, DrinkContainer.TUMBLER),
        listOf(DrinkContainer.GLASS, DrinkContainer.MUG, DrinkContainer.MUG),
        listOf(DrinkContainer.GLASS, DrinkContainer.TUMBLER, DrinkContainer.BOTTLE, DrinkContainer.BOTTLE),
        listOf(DrinkContainer.MUG, DrinkContainer.BOTTLE, DrinkContainer.GLASS, DrinkContainer.GLASS),
        listOf(DrinkContainer.CUP, DrinkContainer.JUG, DrinkContainer.MUG, DrinkContainer.BOTTLE, DrinkContainer.CUP, DrinkContainer.CUP),
        listOf(DrinkContainer.CUP, DrinkContainer.BOTTLE),
    )

    fun history(): Map<Long, List<IntakeEntry>> {
        val hours = listOf(8, 10, 12, 15, 17, 20)
        var id = 100L
        val past = (1..60).associate { offset ->
            val day = historyToday - offset
            val drinks = sampleDays[(offset - 1) % sampleDays.size]
            day to drinks.mapIndexed { index, container ->
                IntakeEntry(container.amountMl, container, day * DAY_MS + hours[index] * 3_600_000L, id = id++)
            }
        }
        return past + (historyToday to todayDrinks)
    }

    fun totals(history: Map<Long, List<IntakeEntry>>): Map<Long, Int> =
        history.mapValues { (_, entries) -> entries.sumOf { it.amountMl } }
}
