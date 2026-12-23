package com.klaudjoshkurta.fishbowl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import com.klaudjoshkurta.fishbowl.ui.app.FishbowlApp
import com.klaudjoshkurta.fishbowl.ui.app.FishbowlAppViewModel
import com.klaudjoshkurta.fishbowl.ui.app.animateSplashExit
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        val splash = installSplashScreen()
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app by viewModels<FishbowlAppViewModel>()
        splash.setKeepOnScreenCondition { app.uiState.value.startDestination == null }
        splash.setOnExitAnimationListener { it.animateSplashExit() }
        setContent { FishbowlApp(app) }
    }
}
