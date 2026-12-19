package com.klaudjoshkurta.hydro.ui.navigation

import androidx.navigation3.runtime.NavKey
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute : NavKey

@Serializable
data object HomeRoute : NavKey

@Serializable
data class CustomAmountRoute(val unit: WaterUnit) : NavKey

@Serializable
data object DailyGoalRoute : NavKey

@Serializable
data object ProfileRoute : NavKey

@Serializable
data object SettingsRoute : NavKey
