package com.klaudjoshkurta.fishbowl.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute : NavKey

@Serializable
data object HistoryRoute : NavKey

@Serializable
data object HomeRoute : NavKey

@Serializable
data class CustomAmountRoute(val unit: WaterUnit) : NavKey

@Serializable
data object DailyGoalRoute : NavKey

@Serializable
data object AboutRoute : NavKey

@Serializable
data object DrinkingTipsRoute : NavKey

@Serializable
data object AchievementsRoute : NavKey

@Serializable
data object MenuRoute : NavKey

@Serializable
data object ProfileRoute : NavKey

@Serializable
data object SettingsRoute : NavKey
