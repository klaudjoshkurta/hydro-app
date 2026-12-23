package com.klaudjoshkurta.fishbowl

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.klaudjoshkurta.fishbowl.ui.app.FishbowlApp
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // FishbowlApp applies FishbowlTheme once, from the saved theme preference.
        setContent { FishbowlApp() }
    }
}
