package com.klaudjoshkurta.fishbowl.ui.home.components

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import androidx.compose.animation.core.animate
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.utils.formatWaterAmount
import kotlin.math.roundToInt
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import com.klaudjoshkurta.fishbowl.ui.components.bounceClickable
import androidx.compose.ui.platform.LocalInspectionMode
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewData

internal class IntakeAnimation(initialMl: Float = 0f) {
    var amountMl by mutableFloatStateOf(initialMl)
        private set
    var phase by mutableFloatStateOf(0f)
        private set

    suspend fun update(totalMl: Int) {
        val start = amountMl
        if (start == totalMl.toFloat()) return
        animate(0f, 1f, animationSpec = FishbowlMotion.Intake.fill) { time, _ ->
            // Leave the last fifth of the animation for the water to settle.
            val rise = FishbowlMotion.Intake.rise(time)
            amountMl = lerp(start, totalMl.toFloat(), rise)
            phase = time
        }
        amountMl = totalMl.toFloat()
        phase = 0f
    }
}

@Composable
internal fun rememberIntakeAnimation(totalMl: Int): IntakeAnimation {
    if (LocalInspectionMode.current) return remember(totalMl) { IntakeAnimation(totalMl.toFloat()) }
    val animation = rememberSaveable(
        saver = Saver(save = { it.amountMl }, restore = { IntakeAnimation(it) }),
    ) { IntakeAnimation() }
    LaunchedEffect(totalMl) { animation.update(totalMl) }
    return animation
}

@Composable
internal fun DailyIntakeHeader(
    animation: IntakeAnimation,
    totalMl: Int,
    goalMl: Int,
    unit: WaterUnit,
    onEditGoal: () -> Unit,
) {
    val goal = remember(goalMl, unit) { formatWaterAmount(goalMl, unit) }
    val total = remember(totalMl, unit) { formatWaterAmount(totalMl, unit) }
    val dailyIntakeLabel = stringResource(R.string.daily_intake, total)
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.padding(horizontal = Space.x6),
    ) {
        Box(Modifier.clearAndSetSemantics { contentDescription = dailyIntakeLabel }) {
            RollingAmount(animation, totalMl, unit)
        }
        Row(
            modifier = Modifier.bounceClickable(
                role = Role.Button,
                onClickLabel = stringResource(R.string.edit_goal),
                onClick = onEditGoal,
            ).padding(horizontal = Space.x3, vertical = Space.x3),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.goal_amount, goal),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            val tint = MaterialTheme.colorScheme.primary
            Canvas(Modifier.padding(start = Space.x2).size(FishbowlSizes.editGoalIcon)) {
                rotate(45f) {
                    val u = size.width / 16f
                    drawRect(tint, Offset(6f * u, 0f), Size(4f * u, 2f * u))
                    drawPath(Path().apply {
                        moveTo(6f * u, 3f * u)
                        lineTo(10f * u, 3f * u)
                        lineTo(10f * u, 13f * u)
                        lineTo(8f * u, 16f * u)
                        lineTo(6f * u, 13f * u)
                        close()
                    }, tint)
                }
            }
        }
    }
}

private class DigitRoll(old: Int, next: Int) {
    val first = old % 10
    // A carry can bring the same digit back after one complete turn.
    val steps = if (next == old) 0 else (next - old - 1) % 10 + 1
}

@Composable
private fun RollingAmount(animation: IntakeAnimation, totalMl: Int, unit: WaterUnit) {
    // Capture the previous reading once, before the bowl starts its next rise.
    val startMl = remember(animation, totalMl) { animation.amountMl }
    val start = formatWaterAmount(startMl.roundToInt(), unit).substringBefore(' ')
    val formatted = formatWaterAmount(totalMl, unit)
    val end = formatted.substringBefore(' ')
    val rolls = remember(start, end) {
        var old = start.toInt()
        var next = end.toInt()
        Array(end.length) {
            val roll = DigitRoll(old, next)
            old /= 10
            next /= 10
            roll
        }
    }
    val measurer = rememberTextMeasurer(cacheSize = 12)
    val amountColor = MaterialTheme.colorScheme.primary
    val style = FishbowlType.intakeAmount.copy(color = amountColor)
    // Retain layouts across intake changes, but observe font resolution inside measurement.
    val digits = remember(measurer, style) {
        derivedStateOf { (0..9).map { measurer.measure(it.toString(), style) } }
    }.value
    val unitText = formatted.substringAfter(' ')
    val suffix = remember(measurer, unitText, amountColor) {
        derivedStateOf { measurer.measure(unitText, FishbowlType.intakeUnit.copy(color = amountColor)) }
    }.value
    val cellWidth = digits.maxOf { it.size.width }.toFloat()
    val cellHeight = digits.maxOf { it.size.height }.toFloat()
    val height = with(LocalDensity.current) { cellHeight.toDp().coerceAtMost(FishbowlSizes.intakeDigitsMaxHeight) }
    val edgeFade = remember(cellHeight) {
        Brush.verticalGradient(
            0f to Color.Transparent, 0.18f to Color.Black,
            0.82f to Color.Black, 1f to Color.Transparent,
            endY = cellHeight,
        )
    }
    // Only the moving digits use the DstIn edge mask.
    val rolling by remember(animation, startMl, totalMl) {
        derivedStateOf { totalMl > startMl && animation.amountMl < totalMl }
    }
    Canvas(Modifier.fillMaxWidth().height(height).graphicsLayer {
        compositingStrategy = if (rolling) CompositingStrategy.Offscreen else CompositingStrategy.Auto
    }) {
        val progress = if (totalMl > startMl) {
            ((animation.amountMl - startMl) / (totalMl - startMl)).coerceIn(0f, 1f)
        } else 1f
        val gap = cellWidth * 0.18f
        val expansion = FishbowlMotion.Intake.digitExpansion(progress)
        val width = lerp(start.length.toFloat(), end.length.toFloat(), expansion) * cellWidth
        val fit = minOf(1f, size.width / (width + gap + suffix.size.width), size.height / cellHeight)
        scale(fit, pivot = center) {
            val right = center.x + (width - gap - suffix.size.width) / 2f
            val top = center.y - cellHeight / 2f
            drawText(suffix, topLeft = Offset(right + gap, top + digits[0].firstBaseline - suffix.firstBaseline))
            val left = right - end.length * cellWidth
            clipRect(left, top, right, top + cellHeight) {
                for (i in rolls.indices) {
                    val roll = rolls[i]
                    val delay = minOf(i, 4) * 0.035f
                    val fraction = ((progress - delay) / 0.86f).coerceIn(0f, 1f)
                    val position = roll.first + roll.steps * fraction
                    val digit = position.toInt()
                    val alpha = if (i >= start.length) expansion else 1f
                    translate(right - (i + 1) * cellWidth, top - (position - digit) * cellHeight) {
                        drawText(digits[digit % 10], topLeft = Offset.Zero, alpha = alpha)
                        if (position > digit) {
                            drawText(digits[(digit + 1) % 10], topLeft = Offset(0f, cellHeight), alpha = alpha)
                        }
                    }
                }
                if (progress < 1f) {
                    translate(left, top) {
                        drawRect(edgeFade, size = Size(right - left, cellHeight), blendMode = BlendMode.DstIn)
                    }
                }
            }
        }
    }
}

@FishbowlPreview
@Composable
private fun DailyIntakeHeaderPreview() {
    PreviewSurface {
        DailyIntakeHeader(
            animation = rememberIntakeAnimation(PreviewData.intakeMl),
            totalMl = PreviewData.intakeMl,
            goalMl = PreviewData.goalMl,
            unit = WaterUnit.ML,
            onEditGoal = {},
        )
    }
}
