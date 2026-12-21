package com.klaudjoshkurta.hydro.ui.app

import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.hydro.domain.model.ThemeMode
import com.klaudjoshkurta.hydro.ui.components.ProvideHydroHaptics
import com.klaudjoshkurta.hydro.ui.navigation.AppNavigation
import com.klaudjoshkurta.hydro.ui.theme.HydroTheme
import com.klaudjoshkurta.hydro.utils.ProvideStickerCache

@Composable
fun HydroApp(
    viewModel: HydroAppViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val dark = when (state.themeMode) {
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
        ProvideHydroHaptics(enabled = state.haptics) {
            ProvideStickerCache {
                AppNavigation(
                    startDestination = state.startDestination,
                    initialFish = state.selectedFish,
                )
            }
        }
    }
}
