package com.klaudjoshkurta.hydro.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

// Call once the artwork is ready. Save only completion so lazy items don't replay on scroll.
@Composable
internal fun Modifier.stickerPop(staggerMillis: Int = 0): Modifier {
    var finished by rememberSaveable { mutableStateOf(false) }
    if (finished) return this

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, keyframes {
            delayMillis = 80 + staggerMillis
            durationMillis = 380
            0f at 0 using FastOutSlowInEasing
            1.12f at 180 using LinearOutSlowInEasing
            0.96f at 285 using FastOutSlowInEasing
            1f at 380
        })
        finished = true
    }
    return graphicsLayer {
        val fraction = progress.value
        alpha = (fraction * 2f).coerceIn(0f, 1f)
        scaleX = 0.38f + 0.62f * fraction
        scaleY = scaleX
        rotationZ = -9f * (1f - fraction)
    }
}
