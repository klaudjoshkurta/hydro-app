package com.klaudjoshkurta.fishbowl.ui.components

import androidx.compose.foundation.interaction.MutableInteractionSource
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
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.ui.theme.Space

@Composable
internal fun FishbowlButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    colors: ButtonColors = ButtonDefaults.buttonColors(),
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    Button(
        onClick = onClick,
        modifier = modifier.pressBounce(source),
        enabled = enabled,
        colors = colors,
        interactionSource = source,
        content = content,
    )
}

@Composable
internal fun FishbowlIconButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    IconButton(onClick, modifier.pressBounce(source), interactionSource = source, content = content)
}

@Composable
internal fun FishbowlTextButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    TextButton(onClick, modifier.pressBounce(source), enabled = enabled,
        interactionSource = source, content = content)
}

@Composable
internal fun FishbowlOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    OutlinedButton(onClick, modifier.pressBounce(source), interactionSource = source, content = content)
}

@FishbowlPreview
@Composable
private fun FishbowlButtonsPreview() {
    PreviewSurface {
        Column(
            modifier = Modifier.padding(Space.x4),
            verticalArrangement = Arrangement.spacedBy(Space.x2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            FishbowlButton(onClick = {}) { Text("Save") }
            FishbowlButton(onClick = {}, enabled = false) { Text("Save") }
            FishbowlOutlinedButton(onClick = {}) { Text("Choose photo") }
            FishbowlTextButton(onClick = {}) { Text("Cancel") }
            FishbowlIconButton(onClick = {}) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = "Add")
            }
        }
    }
}
