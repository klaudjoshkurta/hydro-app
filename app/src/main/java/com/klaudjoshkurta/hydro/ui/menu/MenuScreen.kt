package com.klaudjoshkurta.hydro.ui.menu

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.ui.profile.AvatarColor
import com.klaudjoshkurta.hydro.ui.profile.ProfileAvatar
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.ui.theme.HydroShapes
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.theme.HydroSizes
import com.klaudjoshkurta.hydro.ui.theme.HydroMotion
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.components.WithoutRipple
import com.klaudjoshkurta.hydro.ui.components.bounceClickable
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import com.klaudjoshkurta.hydro.ui.preview.PreviewData

private val MenuTextInset = Space.x2 + HydroStickers.menu.size + Space.x2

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
    val feedback = rememberHydroFeedback()
    val colors = MaterialTheme.colorScheme
    WithoutRipple {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.menu)) },
                    navigationIcon = {
                        HydroIconButton(onClick = {
                            feedback.tap()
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
                    .verticalScroll(rememberScrollState()).padding(Space.x5),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                ProfileAvatar(profileName, avatarColor, sticker)
                if (profileName.isNotBlank()) {
                    Spacer(Modifier.height(Space.x3))
                    Text(
                        profileName,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = androidx.compose.ui.text.style.TextOverflow.Ellipsis,
                    )
                }
                Spacer(Modifier.height(Space.x4))
                HydroButton(onClick = {
                    feedback.tap()
                    onNavigateToProfile()
                }) { Text(stringResource(R.string.edit_profile)) }
                Spacer(Modifier.height(Space.x7))
                Surface(shape = HydroShapes.card, color = colors.surfaceContainerLow) {
                    Column {
                        MenuItem.entries.forEach { item ->
                            MenuRow(item) {
                                feedback.tap()
                                when (item) {
                                    MenuItem.Achievements -> onNavigateToAchievements()
                                    MenuItem.Settings -> onNavigateToSettings()
                                    MenuItem.Tips -> onNavigateToDrinkingTips()
                                    MenuItem.About -> onNavigateToAbout()
                                }
                            }
                            if (item != MenuItem.entries.last()) {
                                HorizontalDivider(Modifier.padding(start = MenuTextInset, end = Space.x5), color = colors.outlineVariant)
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
        modifier = Modifier.fillMaxWidth().bounceClickable(onClick = onClick)
            .padding(start = Space.x2, end = Space.x4, top = Space.x2, bottom = Space.x2),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x2),
    ) {
        StickerImage(
            drawableRes = item.icon,
            staggerMillis = item.ordinal * HydroMotion.Sticker.menuStaggerMillis,
            contentDescription = null,
            spec = HydroStickers.menu,
        )
        Column(Modifier.weight(1f)) {
            Text(stringResource(item.title), style = HydroType.rowTitle)
            Text(stringResource(item.subtitle), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            painterResource(R.drawable.ic_arrow_right),
            contentDescription = null,
            modifier = Modifier.size(HydroSizes.menuChevron),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@HydroPreview
@Composable
private fun MenuScreenPreview() {
    PreviewSurface {
        MenuScreen(
            profileName = PreviewData.name,
            avatarColor = AvatarColor.Lavender,
            sticker = null,
            onNavigateToAchievements = {},
            onNavigateToDrinkingTips = {},
            onNavigateToAbout = {},
            onNavigateBack = {},
            onNavigateToProfile = {},
            onNavigateToSettings = {},
        )
    }
}

@HydroPreview
@Composable
private fun MenuRowPreview() {
    PreviewSurface {
        MenuRow(MenuItem.Achievements, onClick = {})
    }
}
