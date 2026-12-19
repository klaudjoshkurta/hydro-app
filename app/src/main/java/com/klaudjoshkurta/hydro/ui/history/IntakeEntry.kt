package com.klaudjoshkurta.hydro.ui.history

import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer.*
import java.util.Calendar

internal data class IntakeEntry(
    val amountMl: Int,
    val container: DrinkContainer?,
    val timeMillis: Long = System.currentTimeMillis(),
) : java.io.Serializable

// Each sample day is ordered from breakfast to evening, just like live entries.
private val sampleDays = listOf(
    listOf(GLASS, BOTTLE, MUG, TUMBLER, CUP, CUP),
    listOf(MUG, CUP, BOTTLE, TUMBLER),
    listOf(GLASS, MUG, MUG),
    listOf(GLASS, TUMBLER, BOTTLE, BOTTLE),
    listOf(MUG, BOTTLE, GLASS, GLASS),
    listOf(CUP, JUG, MUG, BOTTLE, CUP, CUP),
    listOf(CUP, BOTTLE),
    listOf(MUG, TUMBLER, BOTTLE, GLASS),
    listOf(CUP, BOTTLE, TUMBLER, MUG, CUP, CUP),
    listOf(GLASS, BOTTLE, TUMBLER),
    listOf(MUG, BOTTLE, MUG),
)

internal fun sampleHistory(firstDay: Long): Map<Long, List<IntakeEntry>> {
    val times = listOf(7 to 45, 10 to 15, 12 to 30, 15 to 20, 17 to 45, 20 to 10)
    return (1..60).associate { offset ->
        val day = firstDay - offset
        val drinks = sampleDays[(offset - 1) % sampleDays.size]
        day to drinks.mapIndexed { index, container ->
            val (hour, minute) = times[index]
            val clock = Calendar.getInstance().apply {
                timeInMillis = day * 86_400_000L + 12 * 3_600_000L
                set(Calendar.HOUR_OF_DAY, hour)
                set(Calendar.MINUTE, minute)
            }
            IntakeEntry(container.amountMl, container, clock.timeInMillis)
        }
    }
}
