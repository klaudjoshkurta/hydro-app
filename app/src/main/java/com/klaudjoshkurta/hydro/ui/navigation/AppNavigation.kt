package com.klaudjoshkurta.hydro.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.navigation3.rememberViewModelStoreNavEntryDecorator
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.runtime.rememberSaveableStateHolderNavEntryDecorator
import androidx.navigation3.ui.NavDisplay
import com.klaudjoshkurta.hydro.ui.home.HomeScreen
import com.klaudjoshkurta.hydro.ui.onboarding.OnboardingScreen
import com.klaudjoshkurta.hydro.ui.profile.ProfileScreen
import com.klaudjoshkurta.hydro.ui.settings.SettingsScreen

@Composable
fun AppNavigation(
    startDestination: NavKey,
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(startDestination)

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
                    onNavigateToProfile = { backStack.add(ProfileRoute) },
                    onNavigateToSettings = { backStack.add(SettingsRoute) },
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