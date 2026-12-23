package com.klaudjoshkurta.fishbowl.ui.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.togetherWith
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion

// Keep the travel short so the incoming screen settles like a sticker landing.
internal fun screenTransition(back: Boolean): ContentTransform {
    val enter = fadeIn(FishbowlMotion.Screen.fadeIn) +
        slideIn(FishbowlMotion.Screen.slideIn) { FishbowlMotion.Screen.enterOffset(it, back) } +
        scaleIn(
            animationSpec = FishbowlMotion.entranceSpring,
            initialScale = if (back) FishbowlMotion.Screen.backScale else FishbowlMotion.Screen.forwardScale,
            transformOrigin = FishbowlMotion.Screen.pivot,
        )
    val exit = fadeOut(FishbowlMotion.Screen.fadeOut) +
        slideOut(FishbowlMotion.Screen.slideOut) { FishbowlMotion.Screen.exitOffset(it, back) } +
        scaleOut(FishbowlMotion.Screen.scaleOut, targetScale = FishbowlMotion.Screen.exitScale)
    return enter togetherWith exit
}
