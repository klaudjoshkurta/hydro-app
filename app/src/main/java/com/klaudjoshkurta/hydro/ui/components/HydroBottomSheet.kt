package com.klaudjoshkurta.hydro.ui.components

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun HydroBottomSheet(
    onDismissRequest: () -> Unit,
    sheetGesturesEnabled: Boolean = true,
    content: @Composable ColumnScope.(closeThen: (() -> Unit) -> Unit) -> Unit,
) {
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
    val motion = remember(base) {
        object : MotionScheme by base {
            // A sheet travels farther than a screen, so damp the landing a little more.
            override fun <T> defaultSpatialSpec(): FiniteAnimationSpec<T> =
                spring(dampingRatio = 0.72f, stiffness = 420f)

            // Lift slightly before accelerating down off screen.
            override fun <T> fastEffectsSpec(): FiniteAnimationSpec<T> =
                tween(245, easing = CubicBezierEasing(0.32f, -0.16f, 0.62f, 0.32f))
        }
    }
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
