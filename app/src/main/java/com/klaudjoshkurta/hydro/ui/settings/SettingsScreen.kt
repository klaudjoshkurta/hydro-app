package com.klaudjoshkurta.hydro.ui.settings

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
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
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.ui.theme.HydroShapes
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.theme.HydroSizes
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.components.WithoutRipple
import com.klaudjoshkurta.hydro.ui.components.pressBounce
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import com.klaudjoshkurta.hydro.ui.preview.PreviewData

internal enum class ThemeMode { System, Light, Dark }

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
    val feedback = rememberHydroFeedback()
    val colors = MaterialTheme.colorScheme
    WithoutRipple {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.settings)) },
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
                    shape = HydroShapes.card,
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = Space.x2, end = Space.x5, top = Space.x3, bottom = Space.x3),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Space.x2),
                    ) {
                        StickerImage(R.drawable.container_water_bottle_500ml_17oz, null, HydroStickers.summary)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.daily_goal), style = MaterialTheme.typography.titleMedium)
                            Text("$goalMl ml", style = HydroType.headlineMediumBold, color = colors.primary)
                        }
                        Icon(painterResource(R.drawable.ic_arrow_right), null)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(Space.x3)) {
                    Text(stringResource(R.string.appearance), style = HydroType.sectionTitle)
                    Surface(shape = HydroShapes.selector, color = colors.surfaceContainerLow) {
                        Row(Modifier.fillMaxWidth().selectableGroup().padding(Space.selectorInset)) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = theme == mode
                                Surface(
                                    shape = HydroShapes.selectorOption,
                                    color = if (selected) colors.primary else colors.surfaceContainerLow,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier.selectable(selected, role = Role.RadioButton) {
                                            feedback.tap()
                                            onThemeChange(mode)
                                        }.heightIn(min = HydroSizes.touchTarget),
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
                    Text(stringResource(R.string.feedback), style = HydroType.sectionTitle)
                    Surface(shape = HydroShapes.card, color = colors.surfaceContainerLow) {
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
            Text(title, style = HydroType.rowTitle)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@HydroPreview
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

@HydroPreview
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
