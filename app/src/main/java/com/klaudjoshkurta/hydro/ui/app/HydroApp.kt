package com.klaudjoshkurta.hydro.ui.app

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.klaudjoshkurta.hydro.ui.navigation.AppNavigation
import com.klaudjoshkurta.hydro.utils.ProvideStickerCache

@Composable
fun HydroApp(
    viewModel: HydroAppViewModel = hiltViewModel(),
) {
    val startDestination by viewModel.startDestination.collectAsStateWithLifecycle()

    ProvideStickerCache {
        AppNavigation(startDestination = startDestination)
    }
}
