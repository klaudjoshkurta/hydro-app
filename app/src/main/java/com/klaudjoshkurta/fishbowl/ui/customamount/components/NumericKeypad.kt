package com.klaudjoshkurta.fishbowl.ui.customamount.components

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.unit.Dp
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlShapes
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.components.bounceClickable
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import androidx.compose.ui.unit.dp
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes

@Composable
internal fun NumericKeypad(keyHeight: Dp, onKey: (String) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val feedback = rememberFishbowlFeedback()
    val deleteDigitLabel = stringResource(R.string.delete_digit)
    Column(verticalArrangement = Arrangement.spacedBy(Space.keypadGap)) {
        listOf("1 2 3", "4 5 6", "7 8 9", "Clear 0 ⌫").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Space.keypadGap)) {
                row.split(" ").forEach { key ->
                    val digit = key.first().isDigit()
                    Surface(
                        modifier = Modifier
                            .weight(1f)
                            .height(keyHeight)
                            .bounceClickable(
                                role = Role.Button,
                            ) {
                                feedback.tap()
                                onKey(key)
                            },
                        shape = FishbowlShapes.keypadKey,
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

@FishbowlPreview
@Composable
private fun NumericKeypadPreview() {
    PreviewSurface {
        NumericKeypad(keyHeight = FishbowlSizes.keypadKeyHeight(720.dp), onKey = {})
    }
}
