package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.model.DailyIntake
import com.klaudjoshkurta.fishbowl.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import javax.inject.Inject

class ObserveTodayIntakeUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
    private val dayBoundaryRepository: DayBoundaryRepository,
) {
    // Re-query whenever the local day changes, so the total resets at midnight and follows
    // clock and time zone changes without restarting the app.
    @OptIn(ExperimentalCoroutinesApi::class)
    operator fun invoke(): Flow<DailyIntake> =
        dayBoundaryRepository.observeToday().flatMapLatest { today ->
            combine(
                waterRepository.observeEntriesBetween(today.startMillis, today.endMillis),
                userPreferencesRepository.observeUserProfile(),
            ) { entries, profile ->
                DailyIntake(
                    totalMl = entries.sumOf { it.amountMl },
                    goalMl = profile.dailyGoalMl,
                    entries = entries,
                    dayStartMillis = today.startMillis,
                )
            }
        }
}
