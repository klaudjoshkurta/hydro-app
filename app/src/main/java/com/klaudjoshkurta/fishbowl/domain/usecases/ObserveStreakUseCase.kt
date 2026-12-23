package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import com.klaudjoshkurta.fishbowl.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import com.klaudjoshkurta.fishbowl.utils.localDayKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import java.util.TimeZone
import javax.inject.Inject

/** The number of consecutive days, up to today, on which the daily goal was met. */
class ObserveStreakUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dayBoundaryRepository: DayBoundaryRepository,
) {
    operator fun invoke(): Flow<Int> = combine(
        waterRepository.observeAllEntries(),
        userPreferencesRepository.observeUserProfile().map { it.dailyGoalMl }.distinctUntilChanged(),
        dayBoundaryRepository.observeToday(),
    ) { entries, goalMl, today ->
        currentStreak(entries, goalMl, today.startMillis, dayBoundaryRepository.timeZone())
    }.distinctUntilChanged()

    companion object {
        /**
         * Counts back from today. A day that is still in progress doesn't break the streak:
         * if today's goal isn't met yet, the count starts from yesterday.
         *
         * Past days are measured against the current goal, since earlier goals aren't stored.
         */
        fun currentStreak(
            entries: List<WaterEntry>,
            goalMl: Int,
            todayMillis: Long,
            timeZone: TimeZone,
        ): Int {
            if (goalMl <= 0) return 0
            val totals = HashMap<Long, Int>()
            entries.forEach { entry ->
                val day = localDayKey(entry.timestampMillis, timeZone)
                totals[day] = (totals[day] ?: 0) + entry.amountMl
            }
            fun met(day: Long) = (totals[day] ?: 0) >= goalMl
            val today = localDayKey(todayMillis, timeZone)
            var day = if (met(today)) today else today - 1
            var streak = 0
            while (met(day)) {
                streak++
                day--
            }
            return streak
        }
    }
}
