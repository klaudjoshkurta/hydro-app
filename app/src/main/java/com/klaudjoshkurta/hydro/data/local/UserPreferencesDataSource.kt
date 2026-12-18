package com.klaudjoshkurta.hydro.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject

class UserPreferencesDataSource @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) {
    val userProfile: Flow<UserProfile> = dataStore.data
        .catch { exception ->
            if (exception is IOException) emit(emptyPreferences()) else throw exception
        }
        .map { prefs ->
            UserProfile(
                name = prefs[Keys.USER_NAME].orEmpty(),
                dailyGoalMl = prefs[Keys.DAILY_GOAL_ML] ?: UserProfile.DEFAULT_DAILY_GOAL_ML,
                unit = prefs[Keys.WATER_UNIT]
                    ?.let { runCatching { WaterUnit.valueOf(it) }.getOrNull() }
                    ?: WaterUnit.ML,
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
            )
        }

    suspend fun saveOnboardingProfile(name: String, dailyGoalMl: Int, unit: WaterUnit) {
        dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name
            prefs[Keys.DAILY_GOAL_ML] = dailyGoalMl
            prefs[Keys.WATER_UNIT] = unit.name
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateName(name: String) {
        dataStore.edit { prefs -> prefs[Keys.USER_NAME] = name }
    }

    suspend fun updateDailyGoal(goalMl: Int) {
        dataStore.edit { prefs -> prefs[Keys.DAILY_GOAL_ML] = goalMl }
    }

    suspend fun updateUnit(unit: WaterUnit) {
        dataStore.edit { prefs -> prefs[Keys.WATER_UNIT] = unit.name }
    }

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DAILY_GOAL_ML = intPreferencesKey("daily_goal_ml")
        val WATER_UNIT = stringPreferencesKey("water_unit")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
    }
}