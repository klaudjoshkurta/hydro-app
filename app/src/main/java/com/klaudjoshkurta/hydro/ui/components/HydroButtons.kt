package com.klaudjoshkurta.hydro.ui.components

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
import com.klaudjoshkurta.hydro.ui.preview.HydroPreview
import com.klaudjoshkurta.hydro.ui.preview.PreviewSurface
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.ui.Alignment
import androidx.compose.material3.Text
import androidx.compose.material3.Icon
import androidx.compose.ui.res.painterResource
import com.klaudjoshkurta.hydro.R
import com.klaudjoshkurta.hydro.ui.theme.Space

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
        modifier = modifier.pressBounce(source),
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
    IconButton(onClick, modifier.pressBounce(source), interactionSource = source, content = content)
}

@Composable
internal fun HydroTextButton(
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
internal fun HydroOutlinedButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit,
) {
    val source = remember { MutableInteractionSource() }
    OutlinedButton(onClick, modifier.pressBounce(source), interactionSource = source, content = content)
}

@HydroPreview
@Composable
private fun HydroButtonsPreview() {
    PreviewSurface {
        Column(
            modifier = Modifier.padding(Space.x4),
            verticalArrangement = Arrangement.spacedBy(Space.x2),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            HydroButton(onClick = {}) { Text("Save") }
            HydroButton(onClick = {}, enabled = false) { Text("Save") }
            HydroOutlinedButton(onClick = {}) { Text("Choose photo") }
            HydroTextButton(onClick = {}) { Text("Cancel") }
            HydroIconButton(onClick = {}) {
                Icon(painterResource(R.drawable.ic_plus), contentDescription = "Add")
            }
        }
    }
}
