package com.klaudjoshkurta.fishbowl.utils

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.graphics.graphicsLayer
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion

// Call once the artwork is ready. Save only completion so lazy items don't replay on scroll.
@Composable
internal fun Modifier.stickerPop(staggerMillis: Int = 0): Modifier {
    if (LocalInspectionMode.current) return this
    var finished by rememberSaveable { mutableStateOf(false) }
    if (finished) return this

    val progress = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        progress.animateTo(1f, FishbowlMotion.Sticker.pop(staggerMillis))
        finished = true
    }
    return graphicsLayer {
        val fraction = progress.value
        alpha = (fraction * FishbowlMotion.Sticker.fadeRate).coerceIn(0f, 1f)
        scaleX = FishbowlMotion.Sticker.scale(fraction)
        scaleY = scaleX
        rotationZ = FishbowlMotion.Sticker.initialTilt * (1f - fraction)
    }
}
