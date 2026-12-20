package com.klaudjoshkurta.hydro.ui.navigation

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideIn
import androidx.compose.animation.slideOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset

// Keep the travel short so the incoming screen settles like a sticker landing.
internal fun screenTransition(back: Boolean): ContentTransform {
    val direction = if (back) -1 else 1
    val enter = fadeIn(tween(160, delayMillis = 65, easing = LinearOutSlowInEasing)) +
        slideIn(spring(dampingRatio = 0.68f, stiffness = 420f)) { size ->
            IntOffset(direction * size.width / 5, size.height / 14)
        } +
        scaleIn(
            animationSpec = spring(dampingRatio = 0.55f, stiffness = 380f),
            initialScale = if (back) 0.91f else 0.85f,
            transformOrigin = TransformOrigin(0.5f, 0.65f),
        )
    val exit = fadeOut(tween(125)) +
        slideOut(tween(155, easing = FastOutLinearInEasing)) { size ->
            IntOffset(-direction * size.width / 9, if (back) size.height / 20 else 0)
        } +
        scaleOut(tween(155), targetScale = 0.92f)
    return enter togetherWith exit
}
