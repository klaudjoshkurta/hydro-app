package com.klaudjoshkurta.fishbowl.utils

import androidx.compose.ui.res.stringResource
import androidx.annotation.DrawableRes
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import kotlin.math.roundToInt

private const val ML_PER_OZ = 29.5735

@DrawableRes
fun DrinkContainer.drawableRes(): Int = when (this) {
    DrinkContainer.CUP -> R.drawable.container_small_cup_150ml_5oz
    DrinkContainer.GLASS -> R.drawable.container_glass_250ml_8oz
    DrinkContainer.MUG -> R.drawable.container_mug_350ml_12oz
    DrinkContainer.BOTTLE -> R.drawable.container_water_bottle_500ml_17oz
    DrinkContainer.TUMBLER -> R.drawable.container_tumbler_750ml_25oz
    DrinkContainer.JUG -> R.drawable.container_large_bottle_1000ml_34oz
}

@androidx.compose.runtime.Composable
fun DrinkContainer.label(): String = when (this) {
    DrinkContainer.CUP -> stringResource(R.string.small_cup)
    DrinkContainer.GLASS -> stringResource(R.string.glass)
    DrinkContainer.MUG -> stringResource(R.string.mug)
    DrinkContainer.BOTTLE -> stringResource(R.string.bottle)
    DrinkContainer.TUMBLER -> stringResource(R.string.tumbler)
    DrinkContainer.JUG -> stringResource(R.string.jug)
}

fun formatWaterAmount(amountMl: Int, unit: WaterUnit): String = when (unit) {
    WaterUnit.ML -> "$amountMl ml"
    WaterUnit.OZ -> "${(amountMl / ML_PER_OZ).roundToInt()} oz"
}

fun inputToMl(value: Int, unit: WaterUnit): Int = when (unit) {
    WaterUnit.ML -> value
    WaterUnit.OZ -> (value * ML_PER_OZ).roundToInt()
}
