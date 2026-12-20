package com.klaudjoshkurta.hydro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.IndicationNodeFactory
import androidx.compose.foundation.indication
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.PressInteraction
import androidx.compose.foundation.layout.RowScope
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.drawscope.ContentDrawScope
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.node.DrawModifierNode
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filterIsInstance
import kotlinx.coroutines.launch

internal data object PressBounce : IndicationNodeFactory {
    override fun create(interactionSource: InteractionSource): Modifier.Node = BounceNode(interactionSource)

    private class BounceNode(private val source: InteractionSource) : Modifier.Node(), DrawModifierNode {
        private val compression = Animatable(0f)

        override fun onAttach() {
            coroutineScope.launch {
                source.interactions.filterIsInstance<PressInteraction>().collectLatest { event ->
                    when (event) {
                        is PressInteraction.Press -> compression.animateTo(1f, tween(80))
                        is PressInteraction.Release -> {
                            // Scroll containers can deliver the press and release in the same frame.
                            if (compression.value < 0.75f) compression.animateTo(0.75f, tween(45))
                            compression.animateTo(0f, spring(dampingRatio = 0.46f, stiffness = 520f))
                        }
                        is PressInteraction.Cancel -> compression.animateTo(0f, tween(90))
                    }
                }
            }
        }

        override fun ContentDrawScope.draw() {
            // Cap the travel of each edge at 5 dp, even on a full-width button.
            val depth = minOf(0.13f, 10.dp.toPx() / size.width.coerceAtLeast(1f))
            scale(1f - depth * compression.value) {
                this@draw.drawContent()
            }
        }
    }
}

@Composable
internal fun HydroButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.indication(source, PressBounce),
        enabled = enabled,
        colors = colors,
        interactionSource = source,
        content = content,
    )
}

@Composable
internal fun HydroIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    IconButton(onClick, modifier.indication(source, PressBounce), interactionSource = source, content = content)
}

@Composable
internal fun HydroTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    TextButton(onClick, modifier.indication(source, PressBounce), enabled = enabled,
        interactionSource = source, content = content)
}

@Composable
internal fun HydroOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    OutlinedButton(onClick, modifier.indication(source, PressBounce), interactionSource = source, content = content)
}
