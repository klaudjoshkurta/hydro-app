package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class UpdateUserNameUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(name: String) {
        val trimmed = name.trim()
        require(trimmed.isNotEmpty()) { "Name cannot be blank." }
        userPreferencesRepository.updateName(trimmed)
    }
}

class UpdateDailyGoalUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(goalMl: Int) {
        require(goalMl in UserProfile.MIN_DAILY_GOAL_ML..UserProfile.MAX_DAILY_GOAL_ML) {
            "Daily goal must be between ${UserProfile.MIN_DAILY_GOAL_ML} and ${UserProfile.MAX_DAILY_GOAL_ML} ml."
        }
        userPreferencesRepository.updateDailyGoal(goalMl)
    }
}

class UpdateWaterUnitUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(unit: WaterUnit) {
        userPreferencesRepository.updateUnit(unit)
    }
}