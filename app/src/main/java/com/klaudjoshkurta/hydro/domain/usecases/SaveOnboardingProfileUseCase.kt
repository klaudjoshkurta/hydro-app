package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class SaveOnboardingProfileUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(name: String, dailyGoalMl: Int, unit: WaterUnit) {
        val trimmedName = name.trim()
        require(trimmedName.isNotEmpty()) { "Name cannot be blank." }
        require(dailyGoalMl in UserProfile.MIN_DAILY_GOAL_ML..UserProfile.MAX_DAILY_GOAL_ML) {
            "Daily goal must be between ${UserProfile.MIN_DAILY_GOAL_ML} and ${UserProfile.MAX_DAILY_GOAL_ML} ml."
        }
        userPreferencesRepository.saveOnboardingProfile(
            name = trimmedName,
            dailyGoalMl = dailyGoalMl,
            unit = unit,
        )
    }
}