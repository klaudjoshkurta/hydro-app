package com.klaudjoshkurta.fishbowl.ui.customamount

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlButton
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlIconButton
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import com.klaudjoshkurta.fishbowl.domain.model.WaterUnit
import com.klaudjoshkurta.fishbowl.ui.customamount.components.NumericKeypad
import com.klaudjoshkurta.fishbowl.utils.inputToMl
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlType
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface

@Composable
fun CustomAmountScreen(
    unit: WaterUnit,
    onNavigateBack: () -> Unit,
    onConfirm: (amountMl: Int) -> Unit,
) {
    AmountEntryScreen(
        title = stringResource(R.string.custom_amount),
        confirmLabel = stringResource(R.string.add_water),
        suffix = if (unit == WaterUnit.ML) "ml" else "oz",
        initialAmount = 0,
        range = 1..5000,
        onNavigateBack = onNavigateBack,
        onConfirm = { onConfirm(inputToMl(it, unit)) },
    )
}

@Composable
internal fun AmountEntryScreen(
    title: String,
    confirmLabel: String,
    suffix: String,
    initialAmount: Int,
    range: IntRange,
    onNavigateBack: () -> Unit,
    onConfirm: (Int) -> Unit,
    header: (@Composable () -> Unit)? = null,
) {
    var amount by rememberSaveable { mutableIntStateOf(initialAmount) }
    var replaceOnDigit by rememberSaveable { mutableStateOf(initialAmount != 0) }
    val valid by remember(range) { derivedStateOf { amount in range } }
    val backLabel = stringResource(R.string.back)

    Scaffold { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val viewport = maxHeight
            val keyHeight = FishbowlSizes.keypadKeyHeight(viewport)
            Column(
                modifier = Modifier
                    .widthIn(max = FishbowlSizes.amountMaxWidth)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxOf(viewport, FishbowlSizes.amountMinHeight))
                    .padding(horizontal = Space.x5, vertical = Space.x3),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (header != null) header() else Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    FishbowlIconButton(onClick = onNavigateBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            "←",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.clearAndSetSemantics { contentDescription = backLabel },
                        )
                    }
                    Text(title, modifier = Modifier.padding(horizontal = Space.titleActionInset), style = MaterialTheme.typography.titleLarge)
                }
                AmountDisplay({ amount }, range, suffix, Modifier.weight(1f))
                NumericKeypad(keyHeight = keyHeight) { key ->
                    amount = when (key) {
                        "Clear" -> 0
                        "⌫" -> amount / 10
                        else -> when {
                            replaceOnDigit -> key.toInt()
                            amount.toString().length < range.last.toString().length -> amount * 10 + key.toInt()
                            else -> amount
                        }
                    }
                    replaceOnDigit = false
                }
                Spacer(Modifier.height(Space.x5))
                FishbowlButton(
                    onClick = { onConfirm(amount) },
                    enabled = valid,
                    modifier = Modifier.fillMaxWidth().height(FishbowlSizes.primaryActionHeight),
                ) {
                    Text(confirmLabel, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}

@Composable
private fun AmountDisplay(readAmount: () -> Int, range: IntRange, suffix: String, modifier: Modifier) {
    val amount = readAmount()
    val error = when {
        amount > range.last -> stringResource(R.string.maximum, range.last, suffix)
        amount < range.first && range.first > 1 -> stringResource(R.string.minimum, range.first, suffix)
        else -> null
    }
    val colors = MaterialTheme.colorScheme
    Column(
        modifier = modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = amount.toString(),
            style = FishbowlType.amountEntry,
            color = if (error != null) colors.error else colors.primary,
            maxLines = 1,
            autoSize = FishbowlType.amountAutoSize,
        )
        Text(
            text = error ?: suffix,
            style = MaterialTheme.typography.headlineSmall,
            color = if (error != null) colors.error else colors.onSurfaceVariant,
        )
    }
}

@FishbowlPreview
@Composable
private fun CustomAmountScreenPreview() {
    PreviewSurface {
        CustomAmountScreen(unit = WaterUnit.ML, onNavigateBack = {}, onConfirm = {})
    }
}

@FishbowlPreview
@Composable
private fun AmountEntryPreview() {
    PreviewSurface {
        AmountEntryScreen(
            title = stringResource(R.string.custom_amount),
            confirmLabel = stringResource(R.string.add_water),
            suffix = "ml",
            initialAmount = 350,
            range = 1..5000,
            onNavigateBack = {},
            onConfirm = {},
        )
    }
}
