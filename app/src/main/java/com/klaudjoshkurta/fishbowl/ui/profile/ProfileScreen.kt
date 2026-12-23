package com.klaudjoshkurta.fishbowl.ui.profile

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlButton
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import androidx.compose.ui.res.stringResource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.WithoutRipple
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData

enum class AvatarColor(val background: Color, val ink: Color) {
    Lavender(Color(0xFFEADDFF), Color(0xFF21005D)),
    Sky(Color(0xFFCEE5FF), Color(0xFF143D76)),
    Mint(Color(0xFFBDEEDD), Color(0xFF074A3A)),
    Honey(Color(0xFFFFE6A7), Color(0xFF633F00)),
    Coral(Color(0xFFFFD6CE), Color(0xFF792E20));

    companion object {
        /** The palette entry saved under [name], or the default for an unknown name. */
        fun fromName(name: String): AvatarColor = entries.firstOrNull { it.name == name } ?: Lavender
    }
}

@Composable
internal fun ProfileAvatar(name: String, color: AvatarColor, seed: String) {
    val avatar = rememberLorelei(seed)
    val initials = remember(name) {
        val words = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
        fun String.initial() = substring(0, offsetByCodePoints(0, 1))
        when (words.size) {
            0 -> "FB"
            1 -> words.first().initial()
            else -> words.first().initial() + words.last().initial()
        }.uppercase()
    }
    Surface(shape = FishbowlShapes.circle, color = color.background, contentColor = color.ink) {
        Box(Modifier.size(FishbowlSizes.initialsAvatar), contentAlignment = Alignment.Center) {
            if (avatar != null) Image(avatar, stringResource(R.string.profile_avatar), Modifier.fillMaxSize())
            else Text(initials, style = FishbowlType.displaySmallBold)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun ProfileScreen(
    name: String,
    avatarColor: AvatarColor,
    avatarSeed: String,
    onSave: (String, AvatarColor, String) -> Unit,
    onNavigateBack: () -> Unit,
) {
    var draft by rememberSaveable { mutableStateOf(name) }
    var selected by rememberSaveable { mutableStateOf(avatarColor) }
    val trimmed = draft.trim()
    var seed by rememberSaveable(avatarSeed) { mutableStateOf(avatarSeed) }
    val canSave = trimmed != name || selected != avatarColor || seed != avatarSeed
    val feedback = rememberFishbowlFeedback()
    WithoutRipple {
        Scaffold(
            modifier = Modifier.imePadding(),
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text(stringResource(R.string.edit_profile)) },
                    navigationIcon = {
                        FishbowlIconButton(onClick = {
                            feedback.tap()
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
                    .verticalScroll(rememberScrollState()).padding(Space.x6),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                AvatarEditor(draft, selected, seed) { seed = it }
                Spacer(Modifier.height(Space.x6))
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(stringResource(R.string.avatar_color), style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(Space.x2))
                    Row(Modifier.selectableGroup(), horizontalArrangement = Arrangement.spacedBy(Space.x2)) {
                        AvatarColor.entries.forEach { color ->
                            val colorName = stringResource(when (color) {
                                    AvatarColor.Lavender -> R.string.color_lavender
                                    AvatarColor.Sky -> R.string.color_sky
                                    AvatarColor.Mint -> R.string.color_mint
                                    AvatarColor.Honey -> R.string.color_honey
                                    AvatarColor.Coral -> R.string.color_coral
                            })
                            Box(
                                modifier = Modifier.size(FishbowlSizes.touchTarget)
                                    .semantics { contentDescription = colorName }
                                    .selectable(selected == color, role = Role.RadioButton) {
                                        feedback.tap()
                                        selected = color
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Surface(shape = FishbowlShapes.circle, color = color.background, modifier = Modifier.size(FishbowlSizes.avatarSwatch)) {
                                    if (selected == color) {
                                        Icon(painterResource(R.drawable.ic_check), null, Modifier.padding(Space.checkInset), tint = color.ink)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(Space.x8))
                }
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.display_name)) },
                    placeholder = { Text(stringResource(R.string.fishbowl_user)) },
                    singleLine = true,
                    shape = FishbowlShapes.profileField,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                )
                Spacer(Modifier.height(Space.x7))
                FishbowlButton(
                    modifier = Modifier.fillMaxWidth().heightIn(min = FishbowlSizes.primaryActionHeight),
                    enabled = canSave,
                    onClick = {
                        feedback.tap()
                        onSave(trimmed, selected, seed)
                    },
                ) { Text(stringResource(R.string.save_changes)) }
            }
        }
    }
}

@FishbowlPreview
@Composable
private fun ProfileScreenPreview() {
    PreviewSurface {
        ProfileScreen(
            name = PreviewData.name,
            avatarColor = AvatarColor.Lavender,
            avatarSeed = "Fishbowl",
            onSave = { _, _, _ -> },
            onNavigateBack = {},
        )
    }
}

@FishbowlPreview
@Composable
private fun ProfileAvatarPreview() {
    PreviewSurface {
        ProfileAvatar(PreviewData.name, AvatarColor.Mint, seed = "Fishbowl")
    }
}
