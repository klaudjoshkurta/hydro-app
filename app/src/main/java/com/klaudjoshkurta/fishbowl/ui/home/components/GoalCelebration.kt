package com.klaudjoshkurta.fishbowl.ui.home.components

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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt
import kotlin.random.Random
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface

private val colors = listOf(
    Color(0xFF418AFF), Color(0xFF23CDB6), Color(0xFFFFBA26),
    Color(0xFFFF7362), Color(0xFFAB86FF),
)

private const val SwayRate = 15f
private const val FlutterRate = 14f

private class Confetti(index: Int, random: Random, density: Float) {
    val side = if (index % 2 == 0) -1f else 1f
    val delay = random.nextFloat() * FishbowlMotion.Celebration.maxDelayFraction
    val drift = random.nextFloat() * 0.94f - 0.2f
    val launchSpeed = 2f * sqrt(3f * (0.25f + random.nextFloat() * 0.39f))
    val spin = side * (360f + random.nextFloat() * 720f)
    val radius = (3 + random.nextInt(4)) * density
    val color = colors[index % colors.size]
    val round = index % 3 == 0
    // Include the diagonal of a fully rotated rectangle and its antialiased edge.
    val extent = (if (round) radius else 1.6f * radius) + 1f
    val swaySin = sin(SwayRate * delay)
    val swayCos = cos(SwayRate * delay)
    val flutterSin = sin(FlutterRate * delay)
    val flutterCos = cos(FlutterRate * delay)
}

@Composable
internal fun GoalCelebration(requested: () -> Boolean, onStarted: () -> Unit) {
    var playing by remember { mutableStateOf(false) }
    if (!requested() && !playing) return

    val inspecting = LocalInspectionMode.current
    val density = LocalDensity.current.density
    val pieces = remember(density) {
        val random = if (inspecting) Random(42) else Random.Default
        Array(80) { Confetti(it, random, density) }
    }
    val progress = remember { Animatable(if (inspecting) 0.4f else 0f) }
    LaunchedEffect(Unit) {
        if (inspecting) return@LaunchedEffect
        playing = true
        onStarted()
        progress.animateTo(1f, FishbowlMotion.Celebration.burst)
        playing = false
    }

    // Record the overlay separately from the bowl and rolling digits.
    Canvas(Modifier.fillMaxSize().graphicsLayer()) {
        val time = progress.value
        if (time <= 0f || time >= 1f) return@Canvas
        val fade = minOf((1f - time) * 5f, 1f)
        // Angle subtraction preserves each piece's delay with four trig calls per frame.
        val swaySin = sin(SwayRate * time)
        val swayCos = cos(SwayRate * time)
        val flutterSin = sin(FlutterRate * time)
        val flutterCos = cos(FlutterRate * time)
        for (piece in pieces) {
            val t = time - piece.delay
            if (t <= 0f) continue
            // Launch from both sides of the bowl, with a shared downward acceleration.
            val y = size.height * (0.66f - piece.launchSpeed * t + 3f * t * t)
            if (y < -piece.extent || y > size.height + piece.extent) continue
            val sway = swaySin * piece.swayCos - swayCos * piece.swaySin
            val x = size.width * (0.5f + piece.side * (0.34f - piece.drift * t + 0.025f * sway))
            if (x < -piece.extent || x > size.width + piece.extent) continue
            val center = Offset(x, y)
            val r = piece.radius
            val alpha = minOf(t * 25f, fade)
            if (piece.round) {
                drawCircle(piece.color, r, center, alpha)
                drawCircle(Color.White, r * 0.32f, center - Offset(r, r) * 0.32f, alpha)
            } else {
                val flutter = flutterCos * piece.flutterCos + flutterSin * piece.flutterSin
                val w = r * (0.2f + 0.55f * abs(flutter))
                rotate(piece.spin * t, center) {
                    drawRoundRect(
                        piece.color, center - Offset(w, r * 1.4f), Size(w * 2, r * 2.8f),
                        CornerRadius(r * 0.35f), alpha = alpha,
                    )
                }
            }
        }
    }
}

@FishbowlPreview
@Composable
private fun GoalCelebrationPreview() {
    PreviewSurface {
        GoalCelebration(requested = { true }, onStarted = {})
    }
}
