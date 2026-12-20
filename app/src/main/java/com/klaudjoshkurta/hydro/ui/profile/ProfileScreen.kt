package com.klaudjoshkurta.hydro.ui.profile

import com.klaudjoshkurta.hydro.utils.stickerPop

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.hydro.R

enum class AvatarColor(val background: Color, val ink: Color) {
    Lavender(Color(0xFFEADDFF), Color(0xFF21005D)),
    Sky(Color(0xFFCEE5FF), Color(0xFF143D76)),
    Mint(Color(0xFFBDEEDD), Color(0xFF074A3A)),
    Honey(Color(0xFFFFE6A7), Color(0xFF633F00)),
    Coral(Color(0xFFFFD6CE), Color(0xFF792E20)),
}

@Composable
internal fun ProfileAvatar(name: String, color: AvatarColor, sticker: ImageBitmap?) {
    if (sticker != null) {
        Image(sticker, stringResource(R.string.profile_sticker), Modifier.size(112.dp).stickerPop())
        return
    }
    val initials = remember(name) {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        fun String.initial() = substring(0, offsetByCodePoints(0, 1))
        when (words.size) {
            0 -> "HU"
            1 -> words.first().initial()
            else -> words.first().initial() + words.last().initial()
        }.uppercase()
    }
    Surface(shape = CircleShape, color = color.background, contentColor = color.ink) {
        Box(Modifier.size(104.dp), contentAlignment = Alignment.Center) {
            Text(initials, style = MaterialTheme.typography.displaySmall, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileScreen(
    name: String,
    avatarColor: AvatarColor,
    photo: ProfilePhoto?,
    onSave: (String, AvatarColor, ProfilePhoto?) -> Unit,
    onNavigateBack: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf(name) }
    var selected by rememberSaveable { mutableStateOf(avatarColor) }
    val trimmed = draft.trim()
    val avatar = viewModel { AvatarState(photo) }
    val canSave = trimmed != name || selected != avatarColor || avatar.photo !== photo
    val haptics = LocalHapticFeedback.current
    fun tap() = haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
    CompositionLocalProvider(LocalRippleConfiguration provides null) {
        Scaffold(
            modifier = Modifier.imePadding(),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.edit_profile)) },
                    navigationIcon = {
                        HydroIconButton(onClick = {
                            tap()
                            onNavigateBack()
                        }) {
                            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background),
                )
            },
        ) { padding ->
            Column(
                modifier = Modifier.fillMaxSize().padding(padding)
                    .verticalScroll(rememberScrollState()).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AvatarEditor(draft, selected, avatar)
                Spacer(Modifier.height(24.dp))
                if (avatar.photo == null) {
                    Text(stringResource(R.string.avatar_color), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AvatarColor.entries.forEach { color ->
                            val colorName = stringResource(when (color) {
                                    AvatarColor.Lavender -> R.string.color_lavender
                                    AvatarColor.Sky -> R.string.color_sky
                                    AvatarColor.Mint -> R.string.color_mint
                                    AvatarColor.Honey -> R.string.color_honey
                                    AvatarColor.Coral -> R.string.color_coral
                            })
                            Box(
                                modifier = Modifier.size(48.dp)
                                    .semantics { contentDescription = colorName }
                                    .selectable(selected == color, role = Role.RadioButton) {
                                        tap()
                                        selected = color
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(shape = CircleShape, color = color.background, modifier = Modifier.size(40.dp)) {
                                    if (selected == color) {
                                        Icon(painterResource(R.drawable.ic_check), null, Modifier.padding(9.dp), tint = color.ink)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(32.dp))
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.display_name)) },
                    placeholder = { Text(stringResource(R.string.hydro_user)) },
                    supportingText = { if (avatar.photo == null) Text(stringResource(R.string.initials_hint)) },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )
                Spacer(Modifier.height(28.dp))
                HydroButton(
                    modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                    enabled = canSave,
                    onClick = {
                        tap()
                        onSave(trimmed, selected, avatar.photo)
                    },
                ) { Text(stringResource(R.string.save_changes)) }
            }
        }
    }
}
