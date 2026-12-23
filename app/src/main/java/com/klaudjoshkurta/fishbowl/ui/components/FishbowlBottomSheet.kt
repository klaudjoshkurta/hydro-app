package com.klaudjoshkurta.fishbowl.ui.components

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Surface
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlMotion
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewOverlay
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material3.Text
import com.klaudjoshkurta.fishbowl.ui.theme.Space

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FishbowlBottomSheet(
    onDismissRequest: () -> Unit,
    sheetGesturesEnabled: Boolean = true,
    content: @Composable ColumnScope.(closeThen: (() -> Unit) -> Unit) -> Unit,
) {
    if (LocalInspectionMode.current) {
        PreviewOverlay(Alignment.BottomCenter) {
            Surface(Modifier.fillMaxWidth(), shape = BottomSheetDefaults.ExpandedShape) {
                Column {
                    BottomSheetDefaults.DragHandle(Modifier.align(Alignment.CenterHorizontally))
                    content { action -> action() }
                }
            }
        }
        return
    }
    val state = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    val scope = rememberCoroutineScope()
    var closing by remember { mutableStateOf(false) }
    fun closeThen(action: () -> Unit) {
        if (closing) return
        closing = true
        scope.launch {
            try {
                state.hide()
                if (!state.isVisible) action()
            } finally {
                closing = false
            }
        }
    }

    val base = MaterialTheme.motionScheme
    val motion = remember(base) { FishbowlMotion.sheetScheme(base) }
    MaterialTheme(motionScheme = motion) {
        ModalBottomSheet(
            onDismissRequest = onDismissRequest,
            sheetState = state,
            sheetGesturesEnabled = sheetGesturesEnabled && !closing,
            containerColor = MaterialTheme.colorScheme.surface,
        ) {
            // Keep the sheet motion out of controls, nested dialogs and carousel animations.
            MaterialTheme(motionScheme = base) {
                content(::closeThen)
            }
        }
    }
}

@FishbowlPreview
@Composable
private fun FishbowlBottomSheetPreview() {
    PreviewSurface {
        FishbowlBottomSheet(onDismissRequest = {}) { closeThen ->
            Column(Modifier.padding(Space.x6), verticalArrangement = Arrangement.spacedBy(Space.x3)) {
                Text("Daily goal", style = MaterialTheme.typography.titleLarge)
                Text("2,000 ml")
                FishbowlButton(onClick = { closeThen {} }) { Text("Done") }
            }
        }
    }
}
