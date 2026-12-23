package com.klaudjoshkurta.fishbowl.ui.home.components

import androidx.compose.animation.core.animate
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.fishbowl.domain.model.BowlFish
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.sign
import kotlin.math.sin
import kotlin.random.Random
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import androidx.compose.ui.platform.LocalInspectionMode

// Depth is relative to the available swimming space, from surface (0) to gravel (1).
internal data class FishPose(
    val x: Float = 175f,
    val depth: Float = 0.5f,
    val facing: Float = 1f,
    val tilt: Float = 0f,
    val stretch: Float = 1f,
)

@Composable
internal fun rememberFishMotion(species: BowlFish, running: Boolean): State<FishPose> {
    val pose = remember { mutableStateOf(FishPose()) }
    val path = remember(species) { SwimPath() }
    if (!running || LocalInspectionMode.current) return pose
    LaunchedEffect(path) {
        while (isActive) {
            val start = pose.value
            val move = path.move ?: when (species) {
                BowlFish.JELLYFISH -> pulse(start, jellyfish = true)
                BowlFish.OCTOPUS -> pulse(start, jellyfish = false)
                BowlFish.GOLDFISH -> glide(start, SwimStyle.Goldfish)
                BowlFish.CLOWNFISH -> glide(start, SwimStyle.Clownfish)
                BowlFish.BETTA -> glide(start, SwimStyle.Betta)
                BowlFish.PUFFERFISH -> glide(start, SwimStyle.Pufferfish)
                BowlFish.AXOLOTL -> glide(start, SwimStyle.Axolotl)
            }
            path.move = move
            val remaining = (move.durationMs * (1f - path.progress)).toInt().coerceAtLeast(1)
            animate(path.progress, 1f, animationSpec = FishbowlMotion.Fish.swim(remaining)) { t, _ ->
                path.progress = t
                pose.value = move.sample(t)
            }
            path.move = null
            path.progress = 0f
            delay(move.pauseMs)
        }
    }
    return pose
}

// Keep the interrupted curve across pauses without observing its progress in composition.
private class SwimPath {
    var move: Move? = null
    var progress = 0f
}

private class Move(val durationMs: Int, val pauseMs: Long, val sample: (Float) -> FishPose)

private fun smooth(t: Float) = t * t * (3f - 2f * t)
private fun wave(t: Float) = sin(PI * t).toFloat()
private fun between(low: Float, high: Float) = lerp(low, high, Random.nextFloat())

// Front-facing artwork stays upright. A quick lift gives way to a slower descent.
private fun pulse(start: FishPose, jellyfish: Boolean): Move {
    val duration = if (jellyfish) Random.nextInt(3700, 5500) else Random.nextInt(1600, 2600)
    val pause = if (jellyfish) 80L else Random.nextLong(600, 1600)
    val lift = if (jellyfish) 0.32f else 0.23f
    val peak = if (jellyfish) between(0.04f, 0.22f) else between(0.32f, 0.58f)
    val rest = if (jellyfish) between(0.72f, 0.95f) else 0.94f
    val drift = if (jellyfish) 18f else 50f
    val destination = between(start.x - drift, start.x + drift).coerceIn(135f, 218f)
    val sway = between(-9f, 9f)
    return Move(duration, pause) { t ->
        val thrust = if (t < lift) wave(t / lift) else 0f
        val depth = if (t < lift) lerp(start.depth, peak, smooth(t / lift))
            else lerp(peak, rest, smooth((t - lift) / (1f - lift)))
        val progress = if (jellyfish) smooth(t) else smooth((t / 0.55f).coerceAtMost(1f))
        val swing = wave(2f * t) * wave(t)
        FishPose(
            x = lerp(start.x, destination, progress) + sway * swing,
            depth = depth,
            facing = 1f - thrust * if (jellyfish) 0.12f else 0.07f,
            stretch = 1f + thrust * 0.06f,
            tilt = if (jellyfish) 5f * swing else (destination - start.x) * 0.2f * wave(progress),
        )
    }
}

private enum class SwimStyle(
    val travel: IntRange,
    val speed: IntRange,
    val pause: IntRange,
) {
    Goldfish(19..112, 18..37, 100..850),
    Clownfish(24..65, 50..78, 250..950),
    Betta(54..108, 13..23, 350..1100),
    Pufferfish(10..32, 7..14, 100..350),
    Axolotl(17..47, 10..20, 800..2200),
}

private fun glide(start: FishPose, style: SwimStyle): Move {
    val low = if (style == SwimStyle.Axolotl) 136f else 119f
    val high = if (style == SwimStyle.Axolotl) 214f else 231f
    val left = start.x - low
    val right = high - start.x
    val goLeft = when {
        left < style.travel.first -> false
        right < style.travel.first -> true
        else -> Random.nextBoolean()
    }
    val limit = minOf(style.travel.last.toFloat(), if (goLeft) left else right)
    val distance = between(style.travel.first.toFloat(), limit)
    val x = start.x + if (goLeft) -distance else distance
    val depth = when (style) {
        SwimStyle.Axolotl -> between(0.86f, 0.98f)
        SwimStyle.Pufferfish -> between(0.28f, 0.68f)
        else -> between(0.12f, 0.88f)
    }
    val length = hypot(distance, (depth - start.depth) * 55f)
    val duration = (1000 * length / style.speed.random()).toInt().coerceIn(550, 7200)
    val facing = sign(start.x - x)
    val bend = between(-0.24f, 0.24f)
    return Move(duration, style.pause.random().toLong()) { t ->
        val progress = if (style == SwimStyle.Clownfish) smooth(1f - (1f - t) * (1f - t)) else smooth(t)
        val arc = wave(progress)
        val drift = sin(t * duration * 0.007f)
        val deviation = when (style) {
            SwimStyle.Goldfish -> bend + drift * 0.04f
            SwimStyle.Clownfish -> drift * 0.055f
            SwimStyle.Betta -> 0.22f * wave(2f * t)
            SwimStyle.Pufferfish -> 0.16f * wave(4f * t)
            SwimStyle.Axolotl -> -0.15f
        }
        val turn = if (start.facing.sign != facing) (t * duration / 300f).coerceAtMost(1f) else 1f
        val width = 1f - 0.42f * wave(turn)
        FishPose(
            x = lerp(start.x, x, progress),
            depth = (lerp(start.depth, depth, progress) + arc * deviation).coerceIn(0f, 1f),
            facing = if (turn < 0.5f) start.facing.sign * width else facing * width,
            tilt = -facing * arc * ((depth - start.depth) * 14f + drift * 3f),
        )
    }
}
