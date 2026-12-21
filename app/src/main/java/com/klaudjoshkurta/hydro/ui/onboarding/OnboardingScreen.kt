package com.klaudjoshkurta.hydro.ui.onboarding

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import com.klaudjoshkurta.hydro.ui.components.HydroTextButton
import androidx.compose.ui.res.stringResource
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import com.klaudjoshkurta.hydro.ui.navigation.screenTransition
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.ui.home.FishbowlArtwork
import com.klaudjoshkurta.hydro.ui.home.components.AnimatedFishbowl
import com.klaudjoshkurta.hydro.ui.home.components.FishPickerSheet
import com.klaudjoshkurta.hydro.ui.home.components.displayName
import com.klaudjoshkurta.hydro.ui.home.components.rememberIntakeAnimation
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.text.AnnotatedString
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.ui.customamount.AmountEntryScreen
import com.klaudjoshkurta.hydro.ui.home.components.CarouselEntry
import com.klaudjoshkurta.hydro.ui.home.components.StickerCarousel
import com.klaudjoshkurta.hydro.ui.profile.AvatarColor
import com.klaudjoshkurta.hydro.ui.profile.AvatarEditor
import com.klaudjoshkurta.hydro.ui.profile.ProfilePhoto
import com.klaudjoshkurta.hydro.ui.theme.Space
import com.klaudjoshkurta.hydro.ui.theme.HydroType
import com.klaudjoshkurta.hydro.ui.theme.HydroStickers
import com.klaudjoshkurta.hydro.ui.theme.HydroSizes
import com.klaudjoshkurta.hydro.ui.components.rememberHydroFeedback
import com.klaudjoshkurta.hydro.ui.components.WithoutRipple
import com.klaudjoshkurta.hydro.ui.profile.rememberAvatarState
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import com.klaudjoshkurta.hydro.ui.preview.PreviewData
import com.klaudjoshkurta.hydro.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.hydro.ui.home.components.rememberFishStickers

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun OnboardingScreen(
    fishbowl: FishbowlArtwork?,
    fishStickers: () -> List<ImageBitmap>?,
    fish: BowlFish,
    onFishSelected: (BowlFish) -> Unit,
    goalMl: Int,
    initialStep: Int = 0,
    onOnboardingComplete: (String, Int, BowlFish, ProfilePhoto?) -> Unit,
) {
    val avatar = rememberAvatarState()
    var step by rememberSaveable { mutableIntStateOf(initialStep) }
    var name by rememberSaveable { mutableStateOf("") }
    var goal by rememberSaveable { mutableIntStateOf(goalMl) }
    var picking by rememberSaveable { mutableStateOf(false) }
    val holder = rememberSaveableStateHolder()
    val feedback = rememberHydroFeedback()
    val focus = LocalFocusManager.current
    fun tap() {
        focus.clearFocus()
        feedback.tap()
    }
    fun navigate(page: Int) {
        tap()
        step = page
    }
    BackHandler(enabled = step > 0 || picking) {
        if (picking) picking = false else navigate(step - 1)
    }
    WithoutRipple {
        AnimatedContent(
            targetState = step,
            transitionSpec = { screenTransition(back = targetState < initialState) },
            label = "Onboarding step",
        ) { page ->
            holder.SaveableStateProvider(page) {
                if (page == 2) {
                    AmountEntryScreen(
                        title = stringResource(R.string.daily_goal),
                        confirmLabel = stringResource(R.string.continue_action),
                        suffix = "ml",
                        initialAmount = goal,
                        range = UserProfile.MIN_DAILY_GOAL_ML..UserProfile.MAX_DAILY_GOAL_ML,
                        onNavigateBack = { navigate(1) },
                        onConfirm = {
                            goal = it
                            navigate(3)
                        },
                        header = {
                            StepHeader(page) { navigate(1) }
                            Heading(stringResource(R.string.set_daily_goal))
                        },
                    )
                } else {
                    Scaffold(modifier = Modifier.imePadding()) { padding ->
                        Column(
                            Modifier.fillMaxSize().padding(padding).padding(vertical = Space.x3),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (page == 0) {
                                Row(Modifier.fillMaxWidth().padding(horizontal = Space.x6), horizontalArrangement = Arrangement.End) {
                                    HydroTextButton(onClick = {
                                        tap()
                                        onOnboardingComplete(name.trim(), goal, fish, avatar.photo)
                                    }) { Text(stringResource(R.string.skip)) }
                                }
                            } else {
                                Box(Modifier.padding(horizontal = Space.x5)) {
                                    StepHeader(page) { navigate(page - 1) }
                                }
                            }
                            if (page == 3) {
                                Heading(stringResource(R.string.pick_fish))
                                Text(stringResource(R.string.fish_arrival),
                                    modifier = Modifier.padding(horizontal = Space.x6, vertical = Space.x3),
                                    textAlign = TextAlign.Center)
                                val pager = rememberPagerState(initialPage = fish.ordinal) { BowlFish.entries.size }
                                LaunchedEffect(pager.settledPage) { onFishSelected(BowlFish.entries[pager.settledPage]) }
                                val stickers = fishStickers()
                                if (stickers == null) {
                                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                        CircularProgressIndicator()
                                    }
                                } else {
                                    val entries = BowlFish.entries.mapIndexed { index, species ->
                                            CarouselEntry(stickers[index], AnnotatedString(species.displayName()), HydroStickers.fishScale)
                                    }
                                    Box(Modifier.weight(1f).padding(top = Space.x5)) {
                                        StickerCarousel(
                                            entries = entries,
                                            pagerState = pager,
                                            confirmLabel = stringResource(R.string.start_tracking),
                                            showConfirmText = true,
                                            onConfirm = { onOnboardingComplete(name.trim(), goal, BowlFish.entries[it], avatar.photo) },
                                        )
                                    }
                                }
                            } else {
                                Column(
                                    Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState())
                                        .padding(horizontal = Space.x6, vertical = Space.x3),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center,
                                ) {
                                    if (page == 0) {
                                        Box(Modifier.sizeIn(maxWidth = HydroStickers.onboardingBowlSize).aspectRatio(1f)) {
                                            if (fishbowl != null) {
                                                AnimatedFishbowl(
                                                    artwork = fishbowl,
                                                    selectedFish = fish,
                                                    onFishClick = {
                                                        tap()
                                                        picking = true
                                                    },
                                                    waterMl = 800,
                                                    goalMl = 1000,
                                                    animation = rememberIntakeAnimation(800),
                                                    isForeground = step == page && !picking,
                                                    showMessages = false,
                                                    modifier = Modifier.matchParentSize(),
                                                )
                                            }
                                        }
                                        Heading(stringResource(R.string.welcome))
                                        Text(
                                            stringResource(R.string.welcome_intro),
                                            modifier = Modifier.padding(top = Space.x3),
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    } else {
                                        AvatarEditor(name, AvatarColor.Lavender, avatar)
                                        Spacer(Modifier.height(Space.x6))
                                        Heading(stringResource(R.string.ask_name))
                                        Text(stringResource(R.string.avatar_hint),
                                            modifier = Modifier.padding(vertical = Space.x3), textAlign = TextAlign.Center)
                                        OutlinedTextField(
                                            value = name,
                                            onValueChange = { name = it },
                                            modifier = Modifier.fillMaxWidth().padding(top = Space.x3),
                                            label = { Text(stringResource(R.string.optional_name)) },
                                            singleLine = true,
                                            shape = MaterialTheme.shapes.large,
                                            keyboardOptions = KeyboardOptions(
                                                capitalization = KeyboardCapitalization.Words,
                                                imeAction = ImeAction.Done,
                                            ),
                                        )
                                    }
                                }
                                HydroButton(
                                    modifier = Modifier.padding(horizontal = Space.x6).fillMaxWidth().height(HydroSizes.primaryActionHeight),
                                    onClick = { navigate(page + 1) },
                                ) {
                                    Text(if (page == 0) stringResource(R.string.get_started) else stringResource(R.string.continue_action), style = MaterialTheme.typography.titleMedium)
                                }
                            }
                        }
                    }
                }
            }
        }
        if (picking) fishStickers()?.let { stickers ->
            FishPickerSheet(stickers, fish, onSelect = onFishSelected, onDismiss = { picking = false })
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(text, style = HydroType.headlineMediumBold,
        textAlign = TextAlign.Center, modifier = Modifier.padding(top = Space.x3))
}

@Composable
private fun StepHeader(step: Int, onBack: () -> Unit) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(Space.x3)) {
        HydroIconButton(onClick = onBack) {
            Icon(painterResource(R.drawable.ic_arrow_right), stringResource(R.string.back), Modifier.rotate(180f))
        }
        LinearProgressIndicator(progress = { step / 3f }, modifier = Modifier.weight(1f))
        Text(stringResource(R.string.step_count, step), style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun OnboardingSample(step: Int) {
    val stickers = if (step == 3) rememberFishStickers() else null
    OnboardingScreen(
        fishbowl = if (step == 0) rememberFishbowlSticker() else null,
        fishStickers = { stickers },
        fish = BowlFish.GOLDFISH,
        onFishSelected = {},
        goalMl = PreviewData.goalMl,
        initialStep = step,
        onOnboardingComplete = { _, _, _, _ -> },
    )
}

@HydroPreview
@Composable
private fun WelcomePreview() {
    PreviewSurface {
        OnboardingSample(0)
    }
}

@HydroPreview
@Composable
private fun NameStepPreview() {
    PreviewSurface {
        OnboardingSample(1)
    }
}

@HydroPreview
@Composable
private fun GoalStepPreview() {
    PreviewSurface {
        OnboardingSample(2)
    }
}

@HydroPreview
@Composable
private fun FishStepPreview() {
    PreviewSurface {
        OnboardingSample(3)
    }
}

@HydroPreview
@Composable
private fun StepHeaderPreview() {
    PreviewSurface {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            StepHeader(step = 2, onBack = {})
            Heading(stringResource(R.string.daily_goal))
        }
    }
}
