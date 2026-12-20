package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import com.klaudjoshkurta.hydro.ui.theme.HydroMotion
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface

private val colors = listOf(
    Color(0xFF418AFF), Color(0xFF23CDB6), Color(0xFFFFBA26),
    Color(0xFFFF7362), Color(0xFFAB86FF),
)

private class Confetti(val index: Int, random: Random) {
    val side = if (index % 2 == 0) -1f else 1f
    val delay = random.nextFloat() * HydroMotion.Celebration.maxDelayFraction
    val drift = random.nextFloat() * 0.94f - 0.2f
    val launchSpeed = 2f * sqrt(3f * (0.25f + random.nextFloat() * 0.39f))
    val spin = 360f + random.nextFloat() * 720f
    val radius = (3 + random.nextInt(4)).dp
}

@Composable
internal fun GoalCelebration(requested: Boolean, onStarted: () -> Unit) {
    var playing by remember { mutableStateOf(false) }
    if (!requested && !playing) return

    val inspecting = LocalInspectionMode.current
    val pieces = remember {
        val random = if (inspecting) Random(42) else Random.Default
        List(80) { Confetti(it, random) }
    }
    val progress = remember { Animatable(if (inspecting) 0.4f else 0f) }
    LaunchedEffect(Unit) {
        if (inspecting) return@LaunchedEffect
        playing = true
        onStarted()
        progress.animateTo(1f, HydroMotion.Celebration.burst)
        playing = false
    }

    Canvas(Modifier.fillMaxSize()) {
        val time = progress.value
        for (piece in pieces) {
            val t = time - piece.delay
            if (t <= 0f) continue
            // Launch from both sides of the bowl, with a shared downward acceleration.
            val x = size.width * (0.5f + piece.side * (0.34f - piece.drift * t + 0.025f * sin(15f * t)))
            val y = size.height * (0.66f - piece.launchSpeed * t + 3f * t * t)
            val center = Offset(x, y)
            val r = piece.radius.toPx()
            val color = colors[piece.index % colors.size]
            val alpha = minOf(t * 25f, (1f - time) * 5f, 1f)
            if (piece.index % 3 == 0) {
                drawCircle(color, r, center, alpha)
                drawCircle(Color.White, r * 0.32f, center - Offset(r, r) * 0.32f, alpha)
            } else {
                val w = r * (0.2f + 0.55f * abs(cos(t * 14f)))
                rotate(piece.side * piece.spin * t, center) {
                    drawRoundRect(
                        color, center - Offset(w, r * 1.4f), Size(w * 2, r * 2.8f),
                        CornerRadius(r * 0.35f), alpha = alpha,
                    )
                }
            }
        }
    }
}

@HydroPreview
@Composable
private fun GoalCelebrationPreview() {
    PreviewSurface {
        GoalCelebration(requested = true, onStarted = {})
    }
}
