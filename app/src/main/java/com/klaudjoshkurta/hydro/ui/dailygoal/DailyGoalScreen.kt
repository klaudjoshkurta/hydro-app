package com.klaudjoshkurta.hydro.ui.dailygoal

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import androidx.compose.runtime.Composable
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.ui.customamount.AmountEntryScreen
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import com.klaudjoshkurta.hydro.ui.preview.PreviewData

@Composable
fun DailyGoalScreen(
    goalMl: Int,
    onNavigateBack: () -> Unit,
    onSave: (Int) -> Unit,
) {
    AmountEntryScreen(
        title = stringResource(R.string.daily_goal),
        confirmLabel = stringResource(R.string.save_goal),
        suffix = "ml",
        initialAmount = goalMl,
        range = UserProfile.MIN_DAILY_GOAL_ML..UserProfile.MAX_DAILY_GOAL_ML,
        onNavigateBack = onNavigateBack,
        onConfirm = onSave,
    )
}

@HydroPreview
@Composable
private fun DailyGoalScreenPreview() {
    PreviewSurface {
        DailyGoalScreen(goalMl = PreviewData.goalMl, onNavigateBack = {}, onSave = {})
    }
}
