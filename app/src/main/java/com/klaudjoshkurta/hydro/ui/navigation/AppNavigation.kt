package com.klaudjoshkurta.hydro.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.hydro.domain.model.UserProfile
import com.klaudjoshkurta.hydro.ui.customamount.CustomAmountScreen
import com.klaudjoshkurta.hydro.ui.dailygoal.DailyGoalScreen
import com.klaudjoshkurta.hydro.ui.home.HomeScreen
import com.klaudjoshkurta.hydro.ui.home.components.rememberCarouselStickers
import com.klaudjoshkurta.hydro.ui.home.components.rememberFishStickers
import com.klaudjoshkurta.hydro.ui.home.rememberFishbowlSticker
import com.klaudjoshkurta.hydro.ui.onboarding.OnboardingScreen
import com.klaudjoshkurta.hydro.ui.profile.ProfileScreen
import com.klaudjoshkurta.hydro.ui.settings.SettingsScreen

@Composable
fun AppNavigation(
    startDestination: NavKey,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(startDestination)
    val fishbowl = rememberFishbowlSticker()
    val stickers = rememberCarouselStickers()
    // Give the water picker priority on cold start.
    val fishStickers = if (stickers != null) rememberFishStickers() else null
    var waterMl by rememberSaveable { mutableIntStateOf(0) }
    var goalMl by rememberSaveable { mutableIntStateOf(UserProfile.DEFAULT_DAILY_GOAL_ML) }
    var showAddSheet by rememberSaveable { mutableStateOf(false) }

    NavDisplay(
        backStack = backStack,
        onBack = { backStack.removeLastOrNull() },
        modifier = modifier,
        entryDecorators = listOf(
            rememberSaveableStateHolderNavEntryDecorator(),
            rememberViewModelStoreNavEntryDecorator(),
        ),
        entryProvider = entryProvider {
            entry<OnboardingRoute> {
                OnboardingScreen(
                    onOnboardingComplete = {
                        backStack.clear()
                        backStack.add(HomeRoute)
                    },
                )
            }
            entry<HomeRoute> {
                HomeScreen(
                    fishbowl = fishbowl,
                    waterMl = waterMl,
                    goalMl = goalMl,
                    onEditGoal = { backStack.add(DailyGoalRoute) },
                    onAddWater = { waterMl += it },
                    stickers = stickers,
                    fishStickers = fishStickers,
                    showAddSheet = showAddSheet,
                    sheetVisible = backStack.lastOrNull() == HomeRoute,
                    onShowAddSheet = { showAddSheet = it },
                    onCustomAmount = { backStack.add(CustomAmountRoute(it)) },
                    onNavigateToProfile = { backStack.add(ProfileRoute) },
                    onNavigateToSettings = { backStack.add(SettingsRoute) },
                )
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
                        waterMl += amountMl
                        showAddSheet = false
                        backStack.removeLastOrNull()
                    },
                )
            }
            entry<ProfileRoute> {
                ProfileScreen(
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
            entry<SettingsRoute> {
                SettingsScreen(
                    onNavigateBack = { backStack.removeLastOrNull() },
                )
            }
        },
    )
}
