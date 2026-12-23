package com.klaudjoshkurta.fishbowl.ui.settings

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.utils.StickerImage
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import com.klaudjoshkurta.fishbowl.ui.components.pressBounce
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData
import com.klaudjoshkurta.fishbowl.domain.model.ThemeMode

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun SettingsScreen(
    goalMl: Int,
    onEditGoal: () -> Unit,
    theme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    haptics: Boolean,
    onHapticsChange: (Boolean) -> Unit,
    fishMessages: Boolean,
    onFishMessagesChange: (Boolean) -> Unit,
    onNavigateBack: () -> Unit,
) {
    val feedback = rememberFishbowlFeedback()
    val colors = MaterialTheme.colorScheme
    WithoutRipple {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.settings)) },
                    navigationIcon = {
                        FishbowlIconButton(onClick = {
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
                verticalArrangement = Arrangement.spacedBy(Space.x6),
            ) {
                val goalPress = androidx.compose.runtime.remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier.pressBounce(goalPress),
                    interactionSource = goalPress,
                    onClick = {
                        feedback.tap()
                        onEditGoal()
                    },
                    shape = FishbowlShapes.card,
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = Space.x2, end = Space.x5, top = Space.x3, bottom = Space.x3),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.x2),
                    ) {
                        StickerImage(R.drawable.container_water_bottle_500ml_17oz, null, FishbowlStickers.summary)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.daily_goal), style = MaterialTheme.typography.titleMedium)
                            Text("$goalMl ml", style = FishbowlType.headlineMediumBold, color = colors.primary)
                        }
                        Icon(painterResource(R.drawable.ic_arrow_right), null)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(Space.x3)) {
                    Text(stringResource(R.string.appearance), style = FishbowlType.sectionTitle)
                    Surface(shape = FishbowlShapes.selector, color = colors.surfaceContainerLow) {
                        Row(Modifier.fillMaxWidth().selectableGroup().padding(Space.selectorInset)) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = theme == mode
                                Surface(
                                    shape = FishbowlShapes.selectorOption,
                                    color = if (selected) colors.primary else colors.surfaceContainerLow,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier.selectable(selected, role = Role.RadioButton) {
                                            feedback.tap()
                                            onThemeChange(mode)
                                        }.heightIn(min = FishbowlSizes.touchTarget),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        Text(stringResource(when (mode) {
                                    ThemeMode.System -> R.string.theme_system
                                    ThemeMode.Light -> R.string.theme_light
                                    ThemeMode.Dark -> R.string.theme_dark
                                }), style = MaterialTheme.typography.labelLarge)
                                    }
                                }
                            }
                        }
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(Space.x3)) {
                    Text(stringResource(R.string.feedback), style = FishbowlType.sectionTitle)
                    Surface(shape = FishbowlShapes.card, color = colors.surfaceContainerLow) {
                        Column {
                            SettingSwitch(stringResource(R.string.fish_messages), stringResource(R.string.fish_messages_detail), fishMessages) {
                                feedback.tap()
                                onFishMessagesChange(it)
                            }
                            HorizontalDivider(Modifier.padding(horizontal = Space.x5), color = colors.outlineVariant)
                            SettingSwitch(stringResource(R.string.haptics), stringResource(R.string.haptics_detail), haptics) {
                                feedback.tap()
                                onHapticsChange(it)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(title: String, description: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().toggleable(checked, role = Role.Switch, onValueChange = onChange)
            .padding(Space.x5),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x4),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = FishbowlType.rowTitle)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@FishbowlPreview
@Composable
private fun SettingsScreenPreview() {
    PreviewSurface {
        SettingsScreen(
            goalMl = PreviewData.goalMl,
            onEditGoal = {},
            theme = ThemeMode.System,
            onThemeChange = {},
            haptics = true,
            onHapticsChange = {},
            fishMessages = true,
            onFishMessagesChange = {},
            onNavigateBack = {},
        )
    }
}

@FishbowlPreview
@Composable
private fun SettingSwitchPreview() {
    PreviewSurface {
        SettingSwitch(
            title = stringResource(R.string.haptics),
            description = stringResource(R.string.haptics_detail),
            checked = true,
            onChange = {},
        )
    }
}
