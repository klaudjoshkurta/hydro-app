package com.klaudjoshkurta.fishbowl.data.repository

import com.klaudjoshkurta.fishbowl.data.local.UserPreferencesDataSource
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserPreferencesRepository {

    override fun observeUserProfile(): Flow<UserProfile> = dataSource.userProfile

    override suspend fun saveOnboardingProfile(
        name: String,
        dailyGoalMl: Int,
        unit: WaterUnit,
        fish: BowlFish,
    ) = dataSource.saveOnboardingProfile(name, dailyGoalMl, unit, fish)

    override suspend fun updateName(name: String) = dataSource.updateName(name)

    override suspend fun updateDailyGoal(goalMl: Int) = dataSource.updateDailyGoal(goalMl)

    override suspend fun updateUnit(unit: WaterUnit) = dataSource.updateUnit(unit)

    override suspend fun updateSelectedFish(fish: BowlFish) = dataSource.updateSelectedFish(fish)

    override suspend fun updateTheme(theme: ThemeMode) = dataSource.updateTheme(theme)

    override suspend fun updateHaptics(enabled: Boolean) = dataSource.updateHaptics(enabled)

    override suspend fun updateFishMessages(enabled: Boolean) = dataSource.updateFishMessages(enabled)

    override suspend fun updateAvatarColor(color: String) = dataSource.updateAvatarColor(color)

    override suspend fun updateAvatarSeed(seed: String) = dataSource.updateAvatarSeed(seed)
}
