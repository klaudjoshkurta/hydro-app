package com.klaudjoshkurta.fishbowl.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.viewmodel.compose.rememberViewModelStoreOwner
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import com.klaudjoshkurta.fishbowl.ui.about.AboutScreen
import com.klaudjoshkurta.fishbowl.ui.achievements.AchievementsDestination
import com.klaudjoshkurta.fishbowl.ui.customamount.CustomAmountScreen
import com.klaudjoshkurta.fishbowl.ui.dailygoal.DailyGoalDestination
import com.klaudjoshkurta.fishbowl.ui.drinkingtips.DrinkingTipsScreen
import com.klaudjoshkurta.fishbowl.ui.history.HistoryDestination
import com.klaudjoshkurta.fishbowl.ui.home.HomeDestination
import com.klaudjoshkurta.fishbowl.ui.home.HomeViewModel
import com.klaudjoshkurta.fishbowl.ui.home.components.rememberPickerArtwork
import com.klaudjoshkurta.fishbowl.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.fishbowl.ui.menu.MenuDestination
import com.klaudjoshkurta.fishbowl.ui.onboarding.OnboardingDestination
import com.klaudjoshkurta.fishbowl.ui.profile.ProfileDestination
import com.klaudjoshkurta.fishbowl.ui.settings.SettingsDestination

/** Navigation owns the stack. Destinations collect their own state while visible. */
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
    // Home is the root after onboarding. Its editor needs the same SavedStateHandle
    // even when Home is off screen or the app restores directly into the editor.
    val homeOwner = rememberViewModelStoreOwner()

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
                OnboardingDestination(
                    fishbowl = fishbowl,
                    fishStickers = { pickers?.value?.fish },
                    onCompleted = {
                        backStack.clear()
                        backStack.add(HomeRoute)
                    },
                )
            }
            entry<HomeRoute> {
                HomeDestination(
                    viewModel = hiltViewModel(homeOwner),
                    fishbowl = fishbowl,
                    pickers = pickers,
                    sheetVisible = backStack.lastOrNull() == HomeRoute,
                    onEditGoal = { backStack.add(DailyGoalRoute) },
                    onCustomAmount = { backStack.add(CustomAmountRoute(it)) },
                    onNavigateToMenu = { backStack.add(MenuRoute) },
                    onNavigateToHistory = { backStack.add(HistoryRoute) },
                )
            }
            entry<HistoryRoute> {
                HistoryDestination(
                    stickers = { pickers?.value?.containers },
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<MenuRoute> {
                MenuDestination(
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
                AchievementsDestination(
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<DailyGoalRoute> {
                DailyGoalDestination(
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<CustomAmountRoute> { route ->
                val viewModel: HomeViewModel = hiltViewModel(homeOwner)
                CustomAmountScreen(
                    unit = route.unit,
                    onNavigateBack = { backStack.removeLastOrNull() },
                    onConfirm = { amountMl ->
                        if (backStack.lastOrNull() == route) {
                            viewModel.addCustomAmount(amountMl)
                            backStack.removeLastOrNull()
                        }
                    },
                )
            }
            entry<ProfileRoute> {
                ProfileDestination(
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<SettingsRoute> {
                SettingsDestination(
                    onEditGoal = { backStack.add(DailyGoalRoute) },
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
