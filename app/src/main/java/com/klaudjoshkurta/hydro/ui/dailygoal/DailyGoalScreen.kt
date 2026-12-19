package com.klaudjoshkurta.hydro.ui.dailygoal

import androidx.compose.runtime.Composable
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.ui.customamount.AmountEntryScreen

@Composable
fun DailyGoalScreen(
    goalMl: Int,
    onNavigateBack: () -> Unit,
    onSave: (Int) -> Unit,
) {
    AmountEntryScreen(
        title = "Daily goal",
        confirmLabel = "Save goal",
        suffix = "ml",
        initialAmount = goalMl,
        range = UserProfile.MIN_DAILY_GOAL_ML..UserProfile.MAX_DAILY_GOAL_ML,
        onNavigateBack = onNavigateBack,
        onConfirm = onSave,
    )
}
