package com.klaudjoshkurta.hydro.ui.customamount.components

import com.klaudjoshkurta.hydro.ui.components.PressBounce
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Composable
internal fun NumericKeypad(keyHeight: Dp, onKey: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val haptics = LocalHapticFeedback.current
    val deleteDigitLabel = stringResource(R.string.delete_digit)
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        listOf("1 2 3", "4 5 6", "7 8 9", "Clear 0 ⌫").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.split(" ").forEach { key ->
                    val digit = key.first().isDigit()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(keyHeight)
                            .clickable(
                                interactionSource = null,
                                indication = PressBounce,
                                role = Role.Button,
                            ) {
                                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                                onKey(key)
                            },
                        shape = RoundedCornerShape(22.dp),
                        color = if (digit) colors.surfaceContainerHigh else colors.surface,
                        contentColor = if (digit) colors.onSurface else colors.primary,
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = if (key == "Clear") stringResource(R.string.clear) else key,
                                style = if (key == "Clear") MaterialTheme.typography.titleMedium
                                    else MaterialTheme.typography.headlineMedium,
                                modifier = if (key == "⌫") Modifier.clearAndSetSemantics {
                                    contentDescription = deleteDigitLabel
                                } else Modifier,
                            )
                        }
                    }
                }
            }
        }
    }
}
