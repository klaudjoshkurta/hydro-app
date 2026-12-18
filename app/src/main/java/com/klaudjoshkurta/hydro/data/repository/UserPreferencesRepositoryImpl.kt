package com.klaudjoshkurta.hydro.data.repository

import com.klaudjoshkurta.hydro.data.local.UserPreferencesDataSource
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.domain.repository.UserPreferencesRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class UserPreferencesRepositoryImpl @Inject constructor(
    private val dataSource: UserPreferencesDataSource,
) : UserPreferencesRepository {

    override fun observeUserProfile(): Flow<UserProfile> = dataSource.userProfile

    override suspend fun saveOnboardingProfile(name: String, dailyGoalMl: Int, unit: WaterUnit) {
        dataSource.saveOnboardingProfile(name, dailyGoalMl, unit)
    }

    override suspend fun updateName(name: String) {
        dataSource.updateName(name)
    }

    override suspend fun updateDailyGoal(goalMl: Int) {
        dataSource.updateDailyGoal(goalMl)
    }

    override suspend fun updateUnit(unit: WaterUnit) {
        dataSource.updateUnit(unit)
    }
}