package com.klaudjoshkurta.fishbowl.ui.dailygoal

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import androidx.compose.runtime.Composable
import com.klaudjoshkurta.fishbowl.domain.model.UserProfile
import com.klaudjoshkurta.fishbowl.ui.customamount.AmountEntryScreen
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData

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

@FishbowlPreview
@Composable
private fun DailyGoalScreenPreview() {
    PreviewSurface {
        DailyGoalScreen(goalMl = PreviewData.goalMl, onNavigateBack = {}, onSave = {})
    }
}
