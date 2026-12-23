package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository
import javax.inject.Inject

class UpdateUserNameUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    // The name is optional: a blank one shows the default initials.
    suspend operator fun invoke(name: String) {
        userPreferencesRepository.updateName(name.trim())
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

class UpdateSelectedFishUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(fish: BowlFish) {
        userPreferencesRepository.updateSelectedFish(fish)
    }
}

class UpdateThemeUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(theme: ThemeMode) {
        userPreferencesRepository.updateTheme(theme)
    }
}

class UpdateHapticsUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean) {
        userPreferencesRepository.updateHaptics(enabled)
    }
}

class UpdateFishMessagesUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(enabled: Boolean) {
        userPreferencesRepository.updateFishMessages(enabled)
    }
}

class UpdateAvatarColorUseCase @Inject constructor(
    private val userPreferencesRepository: UserPreferencesRepository,
) {
    suspend operator fun invoke(color: String) {
        require(color.isNotBlank()) { "Avatar color cannot be blank." }
        userPreferencesRepository.updateAvatarColor(color)
    }
}
