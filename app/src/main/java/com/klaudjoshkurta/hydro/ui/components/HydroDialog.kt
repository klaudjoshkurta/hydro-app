package com.klaudjoshkurta.hydro.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.Alignment
import com.klaudjoshkurta.hydro.ui.preview.PreviewOverlay
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.klaudjoshkurta.hydro.ui.theme.HydroMotion
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.klaudjoshkurta.hydro.ui.theme.Space

@Composable
internal fun HydroDialog(
    page: Any,
    onDismissRequest: () -> Unit,
    content: @Composable (closeThen: (() -> Unit) -> Unit) -> Unit,
) {
    if (LocalInspectionMode.current) {
        PreviewOverlay(Alignment.Center) { content { action -> action() } }
        return
    }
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
                progress.animateTo(1f, HydroMotion.entranceSpring)
            } else {
                progress.animateTo(0f, HydroMotion.Dialog.exit)
                action()
            }
        }
        Box(Modifier.graphicsLayer {
            val fraction = progress.value
            alpha = (fraction * HydroMotion.Dialog.fadeRate).coerceIn(0f, 1f)
            scaleX = HydroMotion.Dialog.scale(fraction)
            scaleY = scaleX
            translationY = (1f - fraction) * HydroMotion.Dialog.travel.toPx()
        }) {
            content(::closeThen)
        }
    }
}

@HydroPreview
@Composable
private fun HydroDialogPreview() {
    PreviewSurface {
        HydroDialog(page = Unit, onDismissRequest = {}) { closeThen ->
            Surface(shape = MaterialTheme.shapes.extraLarge) {
                Column(Modifier.padding(Space.x6), verticalArrangement = Arrangement.spacedBy(Space.x3)) {
                    Text("Save changes?", style = MaterialTheme.typography.titleLarge)
                    HydroButton(onClick = { closeThen {} }) { Text("Save") }
                }
            }
        }
    }
}
