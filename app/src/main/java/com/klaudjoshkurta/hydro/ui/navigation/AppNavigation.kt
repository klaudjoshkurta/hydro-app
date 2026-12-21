package com.klaudjoshkurta.hydro.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.hydro.domain.model.BowlFish
import com.klaudjoshkurta.hydro.ui.about.AboutScreen
import com.klaudjoshkurta.hydro.ui.achievements.AchievementsScreen
import com.klaudjoshkurta.hydro.ui.achievements.AchievementsViewModel
import com.klaudjoshkurta.hydro.ui.customamount.CustomAmountScreen
import com.klaudjoshkurta.hydro.ui.dailygoal.DailyGoalScreen
import com.klaudjoshkurta.hydro.ui.drinkingtips.DrinkingTipsScreen
import com.klaudjoshkurta.hydro.ui.history.HistoryScreen
import com.klaudjoshkurta.hydro.ui.history.HistoryViewModel
import com.klaudjoshkurta.hydro.ui.home.HomeScreen
import com.klaudjoshkurta.hydro.ui.home.HomeViewModel
import com.klaudjoshkurta.hydro.ui.home.components.rememberPickerArtwork
import com.klaudjoshkurta.hydro.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.hydro.ui.menu.MenuScreen
import com.klaudjoshkurta.hydro.ui.onboarding.OnboardingScreen
import com.klaudjoshkurta.hydro.ui.onboarding.OnboardingViewModel
import com.klaudjoshkurta.hydro.ui.profile.ProfileScreen
import com.klaudjoshkurta.hydro.ui.profile.ProfileViewModel
import com.klaudjoshkurta.hydro.ui.settings.SettingsScreen
import com.klaudjoshkurta.hydro.ui.settings.SettingsViewModel
import kotlinx.coroutines.channels.Channel

/**
 * Routes and screen wiring only. Each entry gets its ViewModel from [hiltViewModel], scoped to
 * that entry by [rememberViewModelStoreNavEntryDecorator] and cleared when it is popped.
 */
@Composable
fun AppNavigation(
    startDestination: NavKey?,
    initialFish: BowlFish,
    modifier: Modifier = Modifier,
) {
    // Both destinations use the bowl. Overlap its decoding with the profile read.
    val fishbowl = rememberFishbowlSticker { initialFish }
    if (startDestination == null) return

    val backStack = rememberNavBackStack(startDestination)
    val onboarding by remember(backStack) { derivedStateOf { backStack.lastOrNull() == OnboardingRoute } }
    val pickers = if (fishbowl != null) rememberPickerArtwork(fishFirst = onboarding) else null
    // Tells Home to close its add sheet once a custom amount has been logged on its own screen.
    val customAmountLogged = remember { Channel<Unit>(Channel.CONFLATED) }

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
                val viewModel: OnboardingViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(state.completed) {
                    if (state.completed) {
                        backStack.clear()
                        backStack.add(HomeRoute)
                    }
                }
                OnboardingScreen(
                    fishbowl = fishbowl,
                    fishStickers = { pickers?.value?.fish },
                    fish = state.selectedFish,
                    onFishSelected = viewModel::selectFish,
                    goalMl = state.goalMl,
                    onOnboardingComplete = viewModel::complete,
                )
            }
            entry<HomeRoute> {
                val viewModel: HomeViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                LaunchedEffect(viewModel) {
                    for (ignored in customAmountLogged) viewModel.showAddSheet(false)
                }
                HomeScreen(
                    fishbowl = fishbowl,
                    waterMl = state.waterMl,
                    celebrateGoal = { state.celebrateGoal },
                    onCelebrationStarted = viewModel::onCelebrationStarted,
                    goalMl = state.goalMl,
                    unit = state.unit,
                    onEditGoal = { backStack.add(DailyGoalRoute) },
                    onAddWater = viewModel::addWater,
                    pickers = pickers,
                    showAddSheet = state.showAddSheet,
                    sheetVisible = backStack.lastOrNull() == HomeRoute,
                    onShowAddSheet = viewModel::showAddSheet,
                    onCustomAmount = { backStack.add(CustomAmountRoute(it)) },
                    onNavigateToMenu = { backStack.add(MenuRoute) },
                    onNavigateToHistory = { backStack.add(HistoryRoute) },
                    fishMessagesEnabled = state.fishMessages,
                    selectedFish = state.selectedFish,
                    onFishSelected = viewModel::selectFish,
                )
            }
            entry<HistoryRoute> {
                val viewModel: HistoryViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                if (state.loaded) {
                    HistoryScreen(
                        today = state.today,
                        history = state.history,
                        firstDay = state.firstDay,
                        onUpdateEntry = viewModel::updateEntry,
                        onDeleteEntry = viewModel::deleteEntry,
                        stickers = pickers?.value?.containers,
                        goalMl = state.goalMl,
                        onNavigateBack = { backStack.removeLastOrNull() },
                    )
                }
            }
            entry<MenuRoute> {
                val viewModel: ProfileViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                MenuScreen(
                    profileName = state.name,
                    sticker = state.photo?.sticker,
                    avatarColor = state.avatarColor,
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
                val viewModel: AchievementsViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                if (state.loaded) {
                    AchievementsScreen(
                        streakDays = state.streakDays,
                        onNavigateBack = { backStack.removeLastOrNull() },
                    )
                }
            }
            entry<DailyGoalRoute> {
                val viewModel: SettingsViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                // The editor reads its starting value once, so wait for the saved goal.
                if (state.loaded) {
                    DailyGoalScreen(
                        goalMl = state.goalMl,
                        onNavigateBack = { backStack.removeLastOrNull() },
                        onSave = { updatedGoal ->
                            viewModel.setDailyGoal(updatedGoal)
                            backStack.removeLastOrNull()
                        },
                    )
                }
            }
            entry<CustomAmountRoute> { route ->
                // Its own HomeViewModel instance: the write runs in the app scope, so popping
                // this entry right away doesn't cancel it.
                val viewModel: HomeViewModel = hiltViewModel()
                CustomAmountScreen(
                    unit = route.unit,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onConfirm = { amountMl ->
                        viewModel.addCustomAmount(amountMl)
                        customAmountLogged.trySend(Unit)
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<ProfileRoute> {
                val viewModel: ProfileViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                // The form copies its starting values once, so wait for the saved profile.
                if (state.loaded) {
                    ProfileScreen(
                        name = state.name,
                        avatarColor = state.avatarColor,
                        photo = state.photo,
                        onSave = { name, color, photo ->
                            viewModel.save(name, color, photo)
                            backStack.removeLastOrNull()
                        },
                        onNavigateBack = { backStack.removeLastOrNull() },
                    )
                }
            }
            entry<SettingsRoute> {
                val viewModel: SettingsViewModel = hiltViewModel()
                val state by viewModel.uiState.collectAsStateWithLifecycle()
                if (state.loaded) {
                    SettingsScreen(
                        goalMl = state.goalMl,
                        onEditGoal = { backStack.add(DailyGoalRoute) },
                        theme = state.theme,
                        onThemeChange = viewModel::setTheme,
                        haptics = state.haptics,
                        onHapticsChange = viewModel::setHaptics,
                        fishMessages = state.fishMessages,
                        onFishMessagesChange = viewModel::setFishMessages,
                        onNavigateBack = { backStack.removeLastOrNull() },
                    )
                }
            }
        },
    )
}
