package com.klaudjoshkurta.fishbowl.ui.achievements

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlBottomSheet

import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.text.style.TextAlign
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.utils.StickerImage
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import com.klaudjoshkurta.fishbowl.ui.components.bounceClickable
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface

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
fun AchievementsScreen(streakDays: Int, onNavigateBack: () -> Unit) {
    val feedback = rememberFishbowlFeedback()
    val colors = MaterialTheme.colorScheme
    val earnedCount = badges.count { it.days <= streakDays }
    var selectedDays by rememberSaveable { mutableStateOf<Int?>(null) }
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text(stringResource(R.string.achievements)) },
                navigationIcon = {
                    WithoutRipple {
                        FishbowlIconButton(onClick = {
                            feedback.tap()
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
            columns = GridCells.Adaptive(FishbowlSizes.badgeColumnMinWidth),
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(Space.x5),
            verticalArrangement = Arrangement.spacedBy(Space.x5),
        ) {
            item(key = "streak", contentType = "streak", span = { GridItemSpan(maxLineSpan) }) {
                Surface(shape = FishbowlShapes.card, color = colors.surfaceContainerLow) {
                    Row(
                        modifier = Modifier.padding(vertical = Space.x4, horizontal = Space.x3),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        StickerImage(R.drawable.menu_water_drinking_achievements, null, FishbowlStickers.summary)
                        Column(Modifier.weight(1f).padding(end = Space.x3)) {
                            Text(
                                stringResource(R.string.streak, streakDays),
                                style = FishbowlType.featuredTitle,
                            )
                            badges.getOrNull(earnedCount)?.let { next ->
                                LinearProgressIndicator(
                                    progress = { streakDays.toFloat() / next.days },
                                    modifier = Modifier.fillMaxWidth().padding(vertical = Space.rowVertical),
                                )
                                Text(
                                    pluralStringResource(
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
            item(key = "heading", contentType = "heading", span = { GridItemSpan(maxLineSpan) }) {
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
                        .bounceClickable(
                            role = Role.Button,
                            onClickLabel = stringResource(R.string.badge_details),
                        ) {
                            feedback.tap()
                            selectedDays = badge.days
                        }
                        .semantics { stateDescription = if (earned) earnedLabel else lockedLabel },
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    StickerImage(
                        drawableRes = badge.iconFor(streakDays),
                        staggerMillis = index * FishbowlMotion.Sticker.badgeStaggerMillis,
                        contentDescription = null,
                        spec = FishbowlStickers.badge,
                    )
                    Text(
                        pluralStringResource(R.plurals.days, badge.days, badge.days),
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
    FishbowlBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                .padding(horizontal = Space.x7).padding(bottom = Space.x8),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            StickerImage(
                drawableRes = badge.iconFor(streakDays),
                contentDescription = null,
                spec = FishbowlStickers.badgeDetail,
            )
            Text(
                stringResource(R.string.streak, badge.days),
                style = FishbowlType.headlineSmallBold,
            )
            Spacer(Modifier.height(Space.x2))
            Text(
                if (earned) pluralStringResource(R.plurals.badge_earned, badge.days, badge.days)
                else pluralStringResource(R.plurals.badge_unlock, badge.days, badge.days),
                textAlign = TextAlign.Center,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (!earned) {
                Spacer(Modifier.height(Space.x4))
                Text(
                    pluralStringResource(R.plurals.badge_progress, badge.days, streakDays, badge.days),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
        }
    }
}

@FishbowlPreview
@Composable
private fun AchievementsScreenPreview() {
    PreviewSurface {
        AchievementsScreen(streakDays = 18, onNavigateBack = {})
    }
}

@FishbowlPreview
@Composable
private fun EarnedBadgePreview() {
    PreviewSurface {
        BadgeDetailsSheet(badges[2], streakDays = 18, onDismiss = {})
    }
}

@FishbowlPreview
@Composable
private fun LockedBadgePreview() {
    PreviewSurface {
        BadgeDetailsSheet(badges[3], streakDays = 18, onDismiss = {})
    }
}
