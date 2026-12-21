package com.klaudjoshkurta.hydro.data.local

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.domain.model.ThemeMode
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChanged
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
                unit = prefs[Keys.WATER_UNIT].toEnum(WaterUnit.ML),
                onboardingCompleted = prefs[Keys.ONBOARDING_COMPLETED] ?: false,
                selectedFish = prefs[Keys.SELECTED_FISH].toEnum(BowlFish.GOLDFISH),
                theme = prefs[Keys.THEME].toEnum(ThemeMode.System),
                haptics = prefs[Keys.HAPTICS] ?: true,
                fishMessages = prefs[Keys.FISH_MESSAGES] ?: true,
                avatarColor = prefs[Keys.AVATAR_COLOR] ?: UserProfile.DEFAULT_AVATAR_COLOR,
                avatarPath = prefs[Keys.AVATAR_PATH],
            )
        }
        .distinctUntilChanged()

    suspend fun saveOnboardingProfile(
        name: String,
        dailyGoalMl: Int,
        unit: WaterUnit,
        fish: BowlFish,
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = name
            prefs[Keys.DAILY_GOAL_ML] = dailyGoalMl
            prefs[Keys.WATER_UNIT] = unit.name
            prefs[Keys.SELECTED_FISH] = fish.name
            prefs[Keys.ONBOARDING_COMPLETED] = true
        }
    }

    suspend fun updateName(name: String) = set(Keys.USER_NAME, name)

    suspend fun updateDailyGoal(goalMl: Int) = set(Keys.DAILY_GOAL_ML, goalMl)

    suspend fun updateUnit(unit: WaterUnit) = set(Keys.WATER_UNIT, unit.name)

    suspend fun updateSelectedFish(fish: BowlFish) = set(Keys.SELECTED_FISH, fish.name)

    suspend fun updateTheme(theme: ThemeMode) = set(Keys.THEME, theme.name)

    suspend fun updateHaptics(enabled: Boolean) = set(Keys.HAPTICS, enabled)

    suspend fun updateFishMessages(enabled: Boolean) = set(Keys.FISH_MESSAGES, enabled)

    suspend fun updateAvatarColor(color: String) = set(Keys.AVATAR_COLOR, color)

    suspend fun updateAvatarPath(path: String?) {
        dataStore.edit { prefs ->
            if (path == null) prefs.remove(Keys.AVATAR_PATH) else prefs[Keys.AVATAR_PATH] = path
        }
    }

    private suspend fun <T> set(key: Preferences.Key<T>, value: T) {
        dataStore.edit { prefs -> prefs[key] = value }
    }

    private inline fun <reified E : Enum<E>> String?.toEnum(default: E): E =
        this?.let { name -> enumValues<E>().firstOrNull { it.name == name } } ?: default

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val DAILY_GOAL_ML = intPreferencesKey("daily_goal_ml")
        val WATER_UNIT = stringPreferencesKey("water_unit")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val SELECTED_FISH = stringPreferencesKey("selected_fish")
        val THEME = stringPreferencesKey("theme")
        val HAPTICS = booleanPreferencesKey("haptics")
        val FISH_MESSAGES = booleanPreferencesKey("fish_messages")
        val AVATAR_COLOR = stringPreferencesKey("avatar_color")
        val AVATAR_PATH = stringPreferencesKey("avatar_path")
    }
}
