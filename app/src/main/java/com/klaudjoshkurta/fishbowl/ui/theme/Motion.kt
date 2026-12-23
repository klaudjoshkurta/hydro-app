package com.klaudjoshkurta.fishbowl.ui.theme

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.material3.MotionScheme
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import kotlin.random.Random

/** Shared animation specs. Each component owns its progress and interaction state. */
internal object FishbowlMotion {
    val scheme = MotionScheme.expressive()
    val entranceSpring = spring<Float>(dampingRatio = 0.55f, stiffness = 380f)

    object Splash {
        const val durationMillis = 460L
        const val fadeMillis = 180L
        val lift = 18.dp
    }

    object Screen {
        val fadeIn = tween<Float>(160, delayMillis = 65, easing = LinearOutSlowInEasing)
        val slideIn = spring<IntOffset>(dampingRatio = 0.68f, stiffness = 420f)
        const val forwardScale = 0.85f
        const val backScale = 0.91f
        val pivot = TransformOrigin(0.5f, 0.65f)
        val fadeOut = tween<Float>(125)
        val slideOut = tween<IntOffset>(155, easing = FastOutLinearInEasing)
        val scaleOut = tween<Float>(155)
        const val exitScale = 0.92f

        fun enterOffset(size: IntSize, back: Boolean) =
            IntOffset((if (back) -size.width else size.width) / 5, size.height / 14)

        fun exitOffset(size: IntSize, back: Boolean) =
            IntOffset((if (back) size.width else -size.width) / 9, if (back) size.height / 20 else 0)
    }

    // Only the sheet itself needs the extra damping and small lift before dismissal.
    fun sheetScheme(base: MotionScheme): MotionScheme = object : MotionScheme by base {
        override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
            spring(dampingRatio = 0.72f, stiffness = 420f)

        override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
            tween(245, easing = CubicBezierEasing(0.32f, -0.16f, 0.62f, 0.32f))
    }

    object Dialog {
        val exit = tween<Float>(190, easing = CubicBezierEasing(0.3f, -0.3f, 0.65f, 0.4f))
        val travel = 32.dp
        fun scale(progress: Float) = 0.8f + 0.2f * progress
        const val fadeRate = 1.5f
    }

    object Press {
        val compress = tween<Float>(80)
        val quickTap = tween<Float>(45)
        val release = spring<Float>(dampingRatio = 0.46f, stiffness = 520f)
        val cancel = tween<Float>(90)
        const val minimumCompression = 0.75f
        const val depth = 0.13f
        val maxShrink = 10.dp
    }

    object Sticker {
        const val menuStaggerMillis = 45
        const val badgeStaggerMillis = 30
        fun scale(progress: Float) = 0.38f + 0.62f * progress
        const val initialTilt = -9f
        const val fadeRate = 2f

        fun pop(staggerMillis: Int) = keyframes<Float> {
            delayMillis = 80 + staggerMillis
            durationMillis = 380
            0f at 0 using FastOutSlowInEasing
            1.12f at 180 using LinearOutSlowInEasing
            0.96f at 285 using FastOutSlowInEasing
            1f at 380
        }
    }

    // Endpoints only. Swipe progress drives the entire transition.
    object Carousel {
        const val tilt = 11f
        val drop = 12.dp
        const val neighborScale = 0.71f
        const val neighborAlpha = 0.45f
        val titleTravel = 198.dp
    }

    object Intake {
        val fill = tween<Float>(1200, easing = LinearEasing)
        fun rise(time: Float) = FastOutSlowInEasing.transform((time / 0.8f).coerceAtMost(1f))
        fun digitExpansion(progress: Float) = (progress * 3f).coerceAtMost(1f)
    }

    object Fish {
        val arrival = tween<Float>(450)
        fun swim(durationMillis: Int) = tween<Float>(durationMillis, easing = LinearEasing)
        val messageFade = tween<Float>(240)
        const val messageVisibleMillis = 3400L
        fun firstMessageDelayMillis(goalReached: Boolean) =
            if (goalReached) 1300L else Random.nextLong(3500, 6500)
        fun nextMessageDelayMillis() = Random.nextLong(16000, 33000)
    }

    object Celebration {
        val burst = tween<Float>(2100, delayMillis = 350, easing = LinearEasing)
        const val maxDelayFraction = 0.13f
    }
}
