package com.klaudjoshkurta.fishbowl.ui.app

import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.PropertyValuesHolder
import android.view.View
import androidx.core.animation.doOnEnd
import androidx.core.splashscreen.SplashScreenViewProvider
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion

internal fun SplashScreenViewProvider.animateSplashExit() {
    val motion = FishbowlMotion.Splash
    val lift = motion.lift.value * view.resources.displayMetrics.density
    val pop = ObjectAnimator.ofPropertyValuesHolder(
        iconView,
        PropertyValuesHolder.ofFloat(View.SCALE_X, 1f, 0.94f, 1.12f, 0.96f, 0.78f),
        PropertyValuesHolder.ofFloat(View.SCALE_Y, 1f, 0.90f, 1.12f, 0.96f, 0.78f),
        PropertyValuesHolder.ofFloat(View.TRANSLATION_Y, 0f, lift * 0.28f, -lift, 0f, lift * 0.4f),
        PropertyValuesHolder.ofFloat(View.ROTATION, 0f, -4f, 6f, -2f, 0f),
        PropertyValuesHolder.ofFloat(View.ALPHA, 1f, 1f, 1f, 0f, 0f),
    ).apply { duration = motion.durationMillis }
    val fade = ObjectAnimator.ofFloat(view, View.ALPHA, 1f, 0f).apply {
        duration = motion.fadeMillis
        startDelay = motion.durationMillis - motion.fadeMillis
    }
    AnimatorSet().apply {
        playTogether(pop, fade)
        doOnEnd { remove() }
        start()
    }
}
