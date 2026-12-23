package com.klaudjoshkurta.fishbowl.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.clickable
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.hapticfeedback.HapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

private object SilentHaptics : HapticFeedback {
    override fun performHapticFeedback(hapticFeedbackType: HapticFeedbackType) = Unit
}

@Composable
internal fun ProvideFishbowlHaptics(enabled: Boolean, content: @Composable () -> Unit) {
    val haptics = if (enabled) LocalHapticFeedback.current else SilentHaptics
    CompositionLocalProvider(LocalHapticFeedback provides haptics, content = content)
}

internal class FishbowlFeedback(private val haptics: HapticFeedback) {
    fun tap() = haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
    fun pageTick() = haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
}

@Composable
internal fun rememberFishbowlFeedback(): FishbowlFeedback {
    val haptics = LocalHapticFeedback.current
    return remember(haptics) { FishbowlFeedback(haptics) }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun WithoutRipple(content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalRippleConfiguration provides null, content = content)
}

// Keep haptics at the action boundary. A press can be canceled or turn into a swipe.
internal fun Modifier.bounceClickable(
    enabled: Boolean = true,
    role: Role? = null,
    onClickLabel: String? = null,
    onClick: () -> Unit,
) = clickable(
    interactionSource = null,
    indication = PressBounce,
    enabled = enabled,
    role = role,
    onClickLabel = onClickLabel,
    onClick = onClick,
)

// Material controls already own the click and expose their interaction source.
internal fun Modifier.pressBounce(source: InteractionSource) = indication(source, PressBounce)

private data object PressBounce : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): Modifier.Node = BounceNode(interactionSource)

    private class BounceNode(private val source: InteractionSource) : Modifier.Node(), DrawModifierNode {
        private val compression = Animatable(0f)

        override fun onAttach() {
            coroutineScope.launch {
                source.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
                    when (event) {
                        is PressInteraction.Press -> compression.animateTo(1f, FishbowlMotion.Press.compress)
                        is PressInteraction.Release -> {
                            // Scroll containers can deliver the press and release in the same frame.
                            val minimum = FishbowlMotion.Press.minimumCompression
                            if (compression.value < minimum) {
                                compression.animateTo(minimum, FishbowlMotion.Press.quickTap)
                            }
                            compression.animateTo(0f, FishbowlMotion.Press.release)
                        }
                        is PressInteraction.Cancel -> compression.animateTo(0f, FishbowlMotion.Press.cancel)
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            // Cap the travel of each edge at 5 dp, even on a full-width button.
            val depth = minOf(FishbowlMotion.Press.depth, FishbowlMotion.Press.maxShrink.toPx() / size.width.coerceAtLeast(1f))
            scale(1f - depth * compression.value) {
                this@draw.drawContent()
            }
        }
    }
}
