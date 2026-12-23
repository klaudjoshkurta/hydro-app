package com.klaudjoshkurta.hydro.domain.repository

import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.ThemeMode
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observeUserProfile(): Flow<UserProfile>
    suspend fun saveOnboardingProfile(name: String, dailyGoalMl: Int, unit: WaterUnit, fish: BowlFish)
    suspend fun updateName(name: String)
    suspend fun updateDailyGoal(goalMl: Int)
    suspend fun updateUnit(unit: WaterUnit)
    suspend fun updateSelectedFish(fish: BowlFish)
    suspend fun updateTheme(theme: ThemeMode)
    suspend fun updateHaptics(enabled: Boolean)
    suspend fun updateFishMessages(enabled: Boolean)
    suspend fun updateAvatarColor(color: String)

    suspend fun updateAvatarSeed(seed: String)
}
