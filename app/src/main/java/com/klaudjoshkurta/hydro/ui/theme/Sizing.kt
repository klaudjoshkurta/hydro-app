package com.klaudjoshkurta.hydro.ui.theme

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp

/** Component dimensions. Screens choose whether a size is fixed or a minimum. */
internal object HydroSizes {
    val touchTarget = 48.dp
    val primaryActionHeight = 56.dp
    val compactAction = DpSize(100.dp, 64.dp)
    val addIcon = 20.dp
    val loadingStroke = 2.dp
    val confirmIcon = 24.dp
    val editGoalIcon = 16.dp
    val menuChevron = 18.dp

    val amountMaxWidth = 480.dp
    val amountMinHeight = 540.dp
    val intakeDigitsMaxHeight = 96.dp
    fun keypadKeyHeight(viewportHeight: Dp): Dp =
        (viewportHeight * 0.09f).coerceIn(touchTarget, 72.dp)

    val initialsAvatar = 104.dp
    val avatarSwatch = 40.dp
    val portraitCropMaxWidth = 320.dp
    val badgeColumnMinWidth = 104.dp

    val calendarDayHeight = 52.dp
    val calendarProgressRing = 38.dp
    val calendarProgressStroke = 3.dp
    val calendarSelection = 32.dp
    val editIntakeMaxWidth = 420.dp
    val deleteIntakeMaxWidth = 360.dp

    val fishTouchTarget = DpSize(72.dp, 56.dp)
    val speechBubbleTail = 8.dp
    val speechBubbleStroke = 2.dp
    const val pickerHeightFraction = 0.55f
    const val carouselPageFraction = 0.66f
}
