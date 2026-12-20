package com.klaudjoshkurta.hydro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

@Composable
internal fun HydroDialog(
    page: Any,
    onDismissRequest: () -> Unit,
    content: @Composable (closeThen: (() -> Unit) -> Unit) -> Unit,
) {
    val progress = remember(page) { Animatable(0f) }
    var pending by remember(page) { mutableStateOf<(() -> Unit)?>(null) }
    fun closeThen(action: () -> Unit) {
        if (pending == null) pending = action
    }

    Dialog(
        onDismissRequest = { closeThen(onDismissRequest) },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        // Keep the window and scrim in place when switching between related dialogs.
        LaunchedEffect(page, pending) {
            val action = pending
            if (action == null) {
                progress.animateTo(1f, spring(dampingRatio = 0.55f, stiffness = 380f))
            } else {
                progress.animateTo(0f, tween(190, easing = CubicBezierEasing(0.3f, -0.3f, 0.65f, 0.4f)))
                action()
            }
        }
        Box(Modifier.graphicsLayer {
            val fraction = progress.value
            alpha = (fraction * 1.5f).coerceIn(0f, 1f)
            scaleX = 0.8f + 0.2f * fraction
            scaleY = scaleX
            translationY = (1f - fraction) * 32.dp.toPx()
        }) {
            content(::closeThen)
        }
    }
}
