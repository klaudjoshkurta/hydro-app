package com.klaudjoshkurta.hydro.ui.home.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.utils.StickerImage
import com.klaudjoshkurta.hydro.utils.drawableRes
import com.klaudjoshkurta.hydro.utils.formatWaterAmount
import com.klaudjoshkurta.hydro.utils.inputToMl
import com.klaudjoshkurta.hydro.utils.label
import kotlinx.coroutines.launch
import kotlin.math.absoluteValue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddWaterBottomSheet(
    unit: WaterUnit,
    onDismiss: () -> Unit,
    onSelectContainer: (DrinkContainer) -> Unit,
    onAddCustomAmount: (amountMl: Int) -> Unit,
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded),
    )
    var showCustomInput by rememberSaveable { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface,
    ) {
        AnimatedContent(
            targetState = showCustomInput,
            label = "add_water_sheet_mode",
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.9f)
                .navigationBarsPadding()
                .imePadding()
                .padding(bottom = 24.dp),
        ) { isCustom ->
            if (!isCustom) {
                ContainerCarouselContent(
                    unit = unit,
                    onSelectContainer = { container ->
                        onSelectContainer(container)
                        onDismiss()
                    },
                    onCustomClick = { showCustomInput = true },
                )
            } else {
                CustomAmountContent(
                    unit = unit,
                    onBack = { showCustomInput = false },
                    onConfirm = { amountMl ->
                        onAddCustomAmount(amountMl)
                        onDismiss()
                    },
                )
            }
        }
    }
}

@Composable
private fun CustomAmountContent(
    unit: WaterUnit,
    onBack: () -> Unit,
    onConfirm: (amountMl: Int) -> Unit,
) {
    var input by rememberSaveable { mutableStateOf("") }
    val parsed = input.toIntOrNull()
    val isValid = parsed != null && parsed in 1..5000
    val unitSuffix = if (unit == WaterUnit.ML) "ml" else "oz"

    val submit = {
        if (parsed != null && isValid) {
            onConfirm(inputToMl(parsed, unit))
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Text(
            text = "Custom amount",
            style = MaterialTheme.typography.titleLarge,
        )

        OutlinedTextField(
            value = input,
            onValueChange = { raw -> input = raw.filter { it.isDigit() }.take(4) },
            label = { Text("Amount") },
            suffix = { Text(unitSuffix) },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done,
            ),
            keyboardActions = KeyboardActions(onDone = { submit() }),
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            OutlinedButton(
                onClick = onBack,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text("Back")
            }
            Button(
                onClick = submit,
                enabled = isValid,
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Text("Add")
            }
        }
    }
}