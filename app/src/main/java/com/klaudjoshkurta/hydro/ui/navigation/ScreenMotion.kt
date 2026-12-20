package com.klaudjoshkurta.hydro.ui.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.togetherWith
import com.klaudjoshkurta.hydro.ui.theme.HydroMotion

// Keep the travel short so the incoming screen settles like a sticker landing.
internal fun screenTransition(back: Boolean): ContentTransform {
    val enter = fadeIn(HydroMotion.Screen.fadeIn) +
        slideIn(HydroMotion.Screen.slideIn) { HydroMotion.Screen.enterOffset(it, back) } +
        scaleIn(
            animationSpec = HydroMotion.entranceSpring,
            initialScale = if (back) HydroMotion.Screen.backScale else HydroMotion.Screen.forwardScale,
            transformOrigin = HydroMotion.Screen.pivot,
        )
    val exit = fadeOut(HydroMotion.Screen.fadeOut) +
        slideOut(HydroMotion.Screen.slideOut) { HydroMotion.Screen.exitOffset(it, back) } +
        scaleOut(HydroMotion.Screen.scaleOut, targetScale = HydroMotion.Screen.exitScale)
    return enter togetherWith exit
}
