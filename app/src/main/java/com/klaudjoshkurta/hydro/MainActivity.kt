package com.klaudjoshkurta.hydro

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.klaudjoshkurta.hydro.ui.app.HydroApp
import com.klaudjoshkurta.hydro.ui.theme.HydroTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HydroTheme {
                HydroApp()
            }
        }
    }
}