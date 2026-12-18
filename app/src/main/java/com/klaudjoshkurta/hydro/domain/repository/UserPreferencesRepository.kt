package com.klaudjoshkurta.hydro.domain.repository

import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.coroutines.flow.Flow

interface UserPreferencesRepository {
    fun observeUserProfile(): Flow<UserProfile>
    suspend fun saveOnboardingProfile(name: String, dailyGoalMl: Int, unit: WaterUnit)
    suspend fun updateName(name: String)
    suspend fun updateDailyGoal(goalMl: Int)
    suspend fun updateUnit(unit: WaterUnit)
}