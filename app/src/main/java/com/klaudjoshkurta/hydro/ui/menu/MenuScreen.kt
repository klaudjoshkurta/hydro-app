package com.klaudjoshkurta.hydro.ui.menu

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

private enum class MenuItem(val icon: Int, val title: String, val subtitle: String) {
    Achievements(R.drawable.menu_water_drinking_achievements, "Achievements", "Track your hydration milestones"),
    Tips(R.drawable.menu_water_drinking_tips, "Drinking tips", "Build a daily water habit"),
    Settings(R.drawable.menu_settings, "Settings", "Manage your preferences"),
    About(R.drawable.menu_about, "About Hydro", "Learn more about the app"),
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
                    title = { Text("Menu") },
                    navigationIcon = {
                        IconButton(onClick = {
                            tap()
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), "Back", Modifier.rotate(180f))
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
                Button(onClick = {
                    tap()
                    onNavigateToProfile()
                }) { Text("Edit profile") }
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
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick)
            .padding(start = 8.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        StickerImage(
            drawableRes = item.icon,
            contentDescription = null,
            size = 72.dp,
            outlineWidth = 2.dp,
            shadowBlur = 3.dp,
            shadowOffsetY = 2.dp,
        )
        Column(Modifier.weight(1f)) {
            Text(item.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(item.subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            modifier = Modifier.size(18.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}
