package com.klaudjoshkurta.hydro.ui.settings

import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.MutableInteractionSource
import com.klaudjoshkurta.hydro.ui.components.PressBounce
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.utils.StickerImage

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
    val feedback = LocalHapticFeedback.current
    fun tap() = feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
    val colors = MaterialTheme.colorScheme
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        Scaffold(
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.settings)) },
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
                verticalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                val goalPress = androidx.compose.runtime.remember { MutableInteractionSource() }
                Surface(
                    modifier = Modifier.indication(goalPress, PressBounce),
                    interactionSource = goalPress,
                    onClick = {
                        tap()
                        onEditGoal()
                    },
                    shape = RoundedCornerShape(28.dp),
                    color = colors.surfaceContainerLow,
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(start = 8.dp, end = 20.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        StickerImage(R.drawable.container_water_bottle_500ml_17oz, null, 96.dp)
                        Column(Modifier.weight(1f)) {
                            Text(stringResource(R.string.daily_goal), style = MaterialTheme.typography.titleMedium)
                            Text("$goalMl ml", style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold, color = colors.primary)
                        }
                        Icon(painterResource(R.drawable.ic_arrow_right), null)
                    }
                }
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.appearance), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Surface(shape = RoundedCornerShape(32.dp), color = colors.surfaceContainerLow) {
                        Row(Modifier.fillMaxWidth().selectableGroup().padding(4.dp)) {
                            ThemeMode.entries.forEach { mode ->
                                val selected = theme == mode
                                Surface(
                                    shape = RoundedCornerShape(28.dp),
                                    color = if (selected) colors.primary else colors.surfaceContainerLow,
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Box(
                                        modifier = Modifier.selectable(selected, role = Role.RadioButton) {
                                            tap()
                                            onThemeChange(mode)
                                        }.heightIn(min = 48.dp),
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(stringResource(R.string.feedback), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
                    Surface(shape = RoundedCornerShape(28.dp), color = colors.surfaceContainerLow) {
                        Column {
                            SettingSwitch(stringResource(R.string.fish_messages), stringResource(R.string.fish_messages_detail), fishMessages) {
                                tap()
                                onFishMessagesChange(it)
                            }
                            HorizontalDivider(Modifier.padding(horizontal = 20.dp), color = colors.outlineVariant)
                            SettingSwitch(stringResource(R.string.haptics), stringResource(R.string.haptics_detail), haptics) {
                                tap()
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
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}
