package com.klaudjoshkurta.hydro.ui.navigation

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.ui.about.AboutScreen
import com.klaudjoshkurta.hydro.ui.achievements.AchievementsScreen
import com.klaudjoshkurta.hydro.ui.customamount.CustomAmountScreen
import com.klaudjoshkurta.hydro.ui.dailygoal.DailyGoalScreen
import com.klaudjoshkurta.hydro.ui.drinkingtips.DrinkingTipsScreen
import com.klaudjoshkurta.hydro.ui.home.HomeScreen
import com.klaudjoshkurta.hydro.ui.history.HistoryScreen
import com.klaudjoshkurta.hydro.ui.history.IntakeEntry
import com.klaudjoshkurta.hydro.ui.history.rememberToday
import com.klaudjoshkurta.hydro.ui.home.components.rememberPickerArtwork
import com.klaudjoshkurta.hydro.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.hydro.ui.menu.MenuScreen
import com.klaudjoshkurta.hydro.ui.onboarding.OnboardingScreen
import com.klaudjoshkurta.hydro.ui.profile.AvatarColor
import com.klaudjoshkurta.hydro.ui.profile.AvatarState
import androidx.lifecycle.viewmodel.compose.viewModel
import com.klaudjoshkurta.hydro.ui.profile.ProfileScreen
import com.klaudjoshkurta.hydro.ui.settings.SettingsScreen
import com.klaudjoshkurta.hydro.ui.settings.ThemeMode
import com.klaudjoshkurta.hydro.ui.theme.HydroTheme
import com.klaudjoshkurta.hydro.ui.components.ProvideHydroHaptics

@Composable
fun AppNavigation(
    startDestination: NavKey?,
    modifier: Modifier = Modifier,
) {
    var theme by rememberSaveable { mutableStateOf(ThemeMode.System) }
    var haptics by rememberSaveable { mutableStateOf(true) }
    val dark = when (theme) {
        ThemeMode.System -> isSystemInDarkTheme()
        ThemeMode.Light -> false
        ThemeMode.Dark -> true
    }
    val window = LocalActivity.current?.window
    val view = LocalView.current
    if (window != null) {
        SideEffect {
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }
    HydroTheme(darkTheme = dark) {
        ProvideHydroHaptics(enabled = haptics) {
            NavigationContent(startDestination, modifier, theme, { theme = it }, haptics, { haptics = it })
        }
    }
}

@Composable
private fun NavigationContent(
    startDestination: NavKey?,
    modifier: Modifier,
    theme: ThemeMode,
    onThemeChange: (ThemeMode) -> Unit,
    haptics: Boolean,
    onHapticsChange: (Boolean) -> Unit,
) {
    // Both destinations use the bowl. Overlap its decoding with the profile read.
    var selectedFish by rememberSaveable { mutableStateOf(BowlFish.GOLDFISH) }
    val fishbowl = rememberFishbowlSticker { selectedFish }
    if (startDestination == null) return

    val backStack = rememberNavBackStack(startDestination)
    var fishMessages by rememberSaveable { mutableStateOf(true) }
    var profileName by rememberSaveable { mutableStateOf("") }
    var avatarColor by rememberSaveable { mutableStateOf(AvatarColor.Lavender) }
    val avatar = viewModel(key = "sessionAvatar") { AvatarState() }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    val onboarding by remember(backStack) { derivedStateOf { backStack.lastOrNull() == OnboardingRoute } }
    val pickers = if (fishbowl != null || showAddSheet) {
        rememberPickerArtwork(fishFirst = onboarding)
    } else null
    val today = rememberToday()
    val sessionStart = rememberSaveable { today }
    var history by rememberSaveable { mutableStateOf(mapOf(today to emptyList<IntakeEntry>())) }
    val waterMl by remember(today) {
        derivedStateOf { history[today].orEmpty().sumOf { it.amountMl } }
    }
    var goalMl by rememberSaveable { mutableIntStateOf(UserProfile.DEFAULT_DAILY_GOAL_ML) }
    var celebrateGoal by remember(today) { mutableStateOf(false) }
    fun addWater(entry: IntakeEntry) {
        if (waterMl < goalMl && waterMl + entry.amountMl >= goalMl) {
            celebrateGoal = true
        }
        history = history + (today to (history[today].orEmpty() + entry))
    }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier.background(MaterialTheme.colorScheme.background),
        transitionSpec = { screenTransition(back = false) },
        popTransitionSpec = { screenTransition(back = true) },
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<OnboardingRoute> {
                OnboardingScreen(
                    fishbowl = fishbowl,
                    fishStickers = { pickers?.value?.fish },
                    fish = selectedFish,
                    onFishSelected = { selectedFish = it },
                    goalMl = goalMl,
                    onOnboardingComplete = { name, goal, fish, photo ->
                        avatar.photo = photo
                        goalMl = goal
                        profileName = name
                        selectedFish = fish
                        backStack.clear()
                        backStack.add(HomeRoute)
                    },
                )
            }
            entry<HomeRoute> {
                HomeScreen(
                    fishbowl = fishbowl,
                    waterMl = waterMl,
                    celebrateGoal = { celebrateGoal },
                    onCelebrationStarted = { celebrateGoal = false },
                    goalMl = goalMl,
                    onEditGoal = { backStack.add(DailyGoalRoute) },
                    onAddWater = { addWater(IntakeEntry(it.amountMl, it)) },
                    pickers = pickers,
                    showAddSheet = showAddSheet,
                    sheetVisible = backStack.lastOrNull() == HomeRoute,
                    onShowAddSheet = { showAddSheet = it },
                    onCustomAmount = { backStack.add(CustomAmountRoute(it)) },
                    onNavigateToMenu = { backStack.add(MenuRoute) },
                    onNavigateToHistory = { backStack.add(HistoryRoute) },
                    fishMessagesEnabled = fishMessages,
                    selectedFish = selectedFish,
                    onFishSelected = { selectedFish = it },
                )
            }
            entry<HistoryRoute> {
                HistoryScreen(
                    today = today,
                    history = history,
                    sessionStart = sessionStart,
                    onDayChanged = { day, entries -> history = history + (day to entries) },
                    stickers = pickers?.value?.containers,
                    goalMl = goalMl,
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<MenuRoute> {
                MenuScreen(
                    profileName = profileName,
                    sticker = avatar.photo?.sticker,
                    avatarColor = avatarColor,
                    onNavigateToAchievements = { backStack.add(AchievementsRoute) },
                    onNavigateToDrinkingTips = { backStack.add(DrinkingTipsRoute) },
                    onNavigateToAbout = { backStack.add(AboutRoute) },
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onNavigateToProfile = { backStack.add(ProfileRoute) },
                    onNavigateToSettings = { backStack.add(SettingsRoute) },
                )
            }
            entry<AboutRoute> {
                AboutScreen(onNavigateBack = { backStack.removeLastOrNull() })
            }
            entry<DrinkingTipsRoute> {
                DrinkingTipsScreen(onNavigateBack = { backStack.removeLastOrNull() })
            }
            entry<AchievementsRoute> {
                AchievementsScreen(onNavigateBack = { backStack.removeLastOrNull() })
            }
            entry<DailyGoalRoute> {
                DailyGoalScreen(
                    goalMl = goalMl,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onSave = { updatedGoal ->
                        goalMl = updatedGoal
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<CustomAmountRoute> { route ->
                CustomAmountScreen(
                    unit = route.unit,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onConfirm = { amountMl ->
                        addWater(IntakeEntry(amountMl, null))
                        showAddSheet = false
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<ProfileRoute> {
                ProfileScreen(
                    name = profileName,
                    avatarColor = avatarColor,
                    photo = avatar.photo,
                    onSave = { name, color, photo ->
                        avatar.photo = photo
                        profileName = name
                        avatarColor = color
                        backStack.removeLastOrNull()
                    },
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<SettingsRoute> {
                SettingsScreen(
                    goalMl = goalMl,
                    onEditGoal = { backStack.add(DailyGoalRoute) },
                    theme = theme,
                    onThemeChange = onThemeChange,
                    haptics = haptics,
                    onHapticsChange = onHapticsChange,
                    fishMessages = fishMessages,
                    onFishMessagesChange = { fishMessages = it },
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
