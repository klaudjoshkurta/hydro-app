package com.klaudjoshkurta.hydro.ui.customamount

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.ui.components.HydroIconButton
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.TextAutoSize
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.klaudjoshkurta.hydro.domain.model.WaterUnit
import com.klaudjoshkurta.hydro.ui.customamount.components.NumericKeypad
import com.klaudjoshkurta.hydro.utils.inputToMl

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
    val valid = amount in range
    val error = when {
        amount > range.last -> stringResource(R.string.maximum, range.last, suffix)
        amount < range.first && range.first > 1 -> stringResource(R.string.minimum, range.first, suffix)
        else -> null
    }
    val colors = MaterialTheme.colorScheme
    val backLabel = stringResource(R.string.back)

    Scaffold { padding ->
        BoxWithConstraints(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentAlignment = Alignment.TopCenter,
        ) {
            val viewport = maxHeight
            val keyHeight = (viewport * 0.09f).coerceIn(48.dp, 72.dp)
            Column(
                modifier = Modifier
                    .widthIn(max = 480.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .heightIn(min = maxOf(viewport, 540.dp))
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                if (header != null) header() else Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    HydroIconButton(onClick = onNavigateBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            "←",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.clearAndSetSemantics { contentDescription = backLabel },
                        )
                    }
                    Text(title, modifier = Modifier.padding(horizontal = 48.dp), style = MaterialTheme.typography.titleLarge)
                }
                Column(
                    modifier = Modifier.weight(1f)
                        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    Text(
                        text = amount.toString(),
                        style = MaterialTheme.typography.displayLarge,
                        fontSize = 96.sp,
                        lineHeight = 104.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (error != null) colors.error else colors.primary,
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(32.sp, 96.sp),
                    )
                    Text(
                        text = error ?: suffix,
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (error != null) colors.error else colors.onSurfaceVariant,
                    )
                }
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
                Spacer(Modifier.height(20.dp))
                HydroButton(
                    onClick = { onConfirm(amount) },
                    enabled = valid,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Text(confirmLabel, style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
