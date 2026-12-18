package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.model.DailyIntake
import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import com.klaudjoshkurta.hydro.utils.todayRangeMillis
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class ObserveTodayIntakeUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    operator fun invoke(): Flow<DailyIntake> {
        val (startMillis, endMillis) = todayRangeMillis()
        return combine(
            waterRepository.observeEntriesBetween(startMillis, endMillis),
            userPreferencesRepository.observeUserProfile()
        ) { entries, profile ->
            DailyIntake(
                totalMl = entries.sumOf { it.amountMl },
                goalMl = profile.dailyGoalMl,
                entries = entries
            )
        }
    }
}