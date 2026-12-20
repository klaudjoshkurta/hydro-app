package com.klaudjoshkurta.hydro.ui.achievements

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import com.klaudjoshkurta.hydro.ui.components.PressBounce
import com.klaudjoshkurta.hydro.ui.components.HydroBottomSheet

import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage

private data class StreakBadge(val days: Int, val earnedIcon: Int, val lockedIcon: Int) {
    fun iconFor(streakDays: Int) = if (streakDays >= days) earnedIcon else lockedIcon
}

private val badges = listOf(
    StreakBadge(3, R.drawable.badge_3_days, R.drawable.badge_3_days_locked),
    StreakBadge(7, R.drawable.badge_7_days, R.drawable.badge_7_days_locked),
    StreakBadge(14, R.drawable.badge_14_days, R.drawable.badge_14_days_locked),
    StreakBadge(30, R.drawable.badge_30_days, R.drawable.badge_30_days_locked),
    StreakBadge(60, R.drawable.badge_60_days, R.drawable.badge_60_days_locked),
    StreakBadge(100, R.drawable.badge_100_days, R.drawable.badge_100_days_locked),
    StreakBadge(180, R.drawable.badge_180_days, R.drawable.badge_180_days_locked),
    StreakBadge(365, R.drawable.badge_365_days, R.drawable.badge_365_days_locked),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AchievementsScreen(onNavigateBack: () -> Unit) {
    val haptics = LocalHapticFeedback.current
    val colors = MaterialTheme.colorScheme
    // Sample streak until daily history is connected.
    val streakDays = 18
    val earnedCount = badges.count { it.days <= streakDays }
    var selectedDays by rememberSaveable { mutableStateOf<Int?>(null) }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.achievements)) },
                navigationIcon = {
                    CompositionLocalProvider(LocalRippleConfiguration provides null) {
                        HydroIconButton(onClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
            )
        },
    ) { padding ->
        LazyVerticalGrid(
            columns = GridCells.Adaptive(104.dp),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(20.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Surface(shape = RoundedCornerShape(28.dp), color = colors.surfaceContainerLow) {
                    Row(
                        modifier = Modifier.padding(vertical = 16.dp, horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StickerImage(R.drawable.menu_water_drinking_achievements, null, 96.dp)
                        Column(Modifier.weight(1f).padding(end = 12.dp)) {
                            Text(
                                stringResource(R.string.streak, streakDays),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                            )
                            badges.getOrNull(earnedCount)?.let { next ->
                                LinearProgressIndicator(
                                    progress = { streakDays.toFloat() / next.days },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                                )
                                Text(
                                    androidx.compose.ui.res.pluralStringResource(
                                        R.plurals.next_badge, next.days - streakDays, next.days - streakDays,
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.onSurfaceVariant,
                                )
                            }
                        }
                    }
                }
            }
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(stringResource(R.string.badges), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
                    Text(stringResource(R.string.badges_earned, earnedCount, badges.size), color = colors.primary, style = MaterialTheme.typography.labelLarge)
                }
            }
            itemsIndexed(badges, key = { _, badge -> badge.days }) { index, badge ->
                val earned = badge.days <= streakDays
                val lockedLabel = stringResource(R.string.locked)
                val earnedLabel = stringResource(R.string.earned)
                Column(
                    modifier = Modifier
                        .clickable(
                            interactionSource = null,
                            indication = PressBounce,
                            role = Role.Button,
                            onClickLabel = stringResource(R.string.badge_details),
                        ) {
                            haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                            selectedDays = badge.days
                        }
                        .semantics { stateDescription = if (earned) earnedLabel else lockedLabel },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StickerImage(
                        drawableRes = badge.iconFor(streakDays),
                        staggerMillis = index * 30,
                        contentDescription = null,
                        size = 112.dp,
                        outlineWidth = 3.dp,
                        shadowBlur = 4.dp,
                        shadowOffsetY = 2.dp,
                    )
                    Text(
                        stringResource(R.string.days, badge.days),
                        style = MaterialTheme.typography.titleSmall,
                        color = if (earned) colors.onSurface else colors.onSurfaceVariant,
                    )
                }
            }
        }
    }

    badges.firstOrNull { it.days == selectedDays }?.let { badge ->
        BadgeDetailsSheet(badge, streakDays, onDismiss = { selectedDays = null })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun BadgeDetailsSheet(badge: StreakBadge, streakDays: Int, onDismiss: () -> Unit) {
    val earned = streakDays >= badge.days
    HydroBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp).padding(bottom = 32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StickerImage(
                drawableRes = badge.iconFor(streakDays),
                contentDescription = null,
                size = 240.dp,
                outlineWidth = 6.dp,
                shadowBlur = 8.dp,
                shadowOffsetY = 4.dp,
            )
            Text(
                stringResource(R.string.streak, badge.days),
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (earned) stringResource(R.string.badge_earned, badge.days)
                else stringResource(R.string.badge_unlock, badge.days),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!earned) {
                Spacer(Modifier.height(16.dp))
                Text(
                    stringResource(R.string.badge_progress, streakDays, badge.days),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}
