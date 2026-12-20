package com.klaudjoshkurta.hydro.ui.menu

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import com.klaudjoshkurta.hydro.ui.components.PressBounce
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.ui.profile.AvatarColor
import com.klaudjoshkurta.hydro.ui.profile.ProfileAvatar
import com.klaudjoshkurta.hydro.utils.StickerImage

private enum class MenuItem(val icon: Int, val title: Int, val subtitle: Int) {
    Achievements(R.drawable.menu_water_drinking_achievements, R.string.achievements, R.string.achievements_summary),
    Tips(R.drawable.menu_water_drinking_tips, R.string.tips, R.string.tips_summary),
    Settings(R.drawable.menu_settings, R.string.settings, R.string.settings_summary),
    About(R.drawable.menu_about, R.string.about, R.string.about_summary),
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(
    profileName: String,
    avatarColor: AvatarColor,
    sticker: ImageBitmap?,
    onNavigateToAchievements: () -> Unit,
    onNavigateToDrinkingTips: () -> Unit,
    onNavigateToAbout: () -> Unit,
    onNavigateBack: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSettings: () -> Unit,
) {
    val haptics = LocalHapticFeedback.current
    fun tap() = haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.menu)) },
                    navigationIcon = {
                        HydroIconButton(onClick = {
                            tap()
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = colors.background),
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .verticalScroll(rememberScrollState()).padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProfileAvatar(profileName, avatarColor, sticker)
                if (profileName.isNotBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        profileName,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(16.dp))
                HydroButton(onClick = {
                    tap()
                    onNavigateToProfile()
                }) { Text(stringResource(R.string.edit_profile)) }
                Spacer(Modifier.height(28.dp))
                Surface(shape = RoundedCornerShape(28.dp), color = colors.surfaceContainerLow) {
                    Column {
                        MenuItem.entries.forEach { item ->
                            MenuRow(item) {
                                tap()
                                when (item) {
                                    MenuItem.Achievements -> onNavigateToAchievements()
                                    MenuItem.Settings -> onNavigateToSettings()
                                    MenuItem.Tips -> onNavigateToDrinkingTips()
                                    MenuItem.About -> onNavigateToAbout()
                                }
                            }
                            if (item != MenuItem.entries.last()) {
                                HorizontalDivider(Modifier.padding(start = 88.dp, end = 20.dp), color = colors.outlineVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MenuRow(item: MenuItem, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clickable(interactionSource = null, indication = PressBounce, onClick = onClick)
            .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StickerImage(
            drawableRes = item.icon,
            staggerMillis = item.ordinal * 45,
            contentDescription = null,
            size = 72.dp,
            outlineWidth = 2.dp,
            shadowBlur = 3.dp,
            shadowOffsetY = 2.dp,
        )
        Column(Modifier.weight(1f)) {
            Text(stringResource(item.title), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(stringResource(item.subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
