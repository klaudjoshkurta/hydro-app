package com.klaudjoshkurta.hydro.ui.customamount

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
    var amount by rememberSaveable { mutableIntStateOf(0) }
    val suffix = if (unit == WaterUnit.ML) "ml" else "oz"
    val valid = amount in 1..5000
    val colors = MaterialTheme.colorScheme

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
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    IconButton(onClick = onNavigateBack, modifier = Modifier.align(Alignment.CenterStart)) {
                        Text(
                            "←",
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.clearAndSetSemantics { contentDescription = "Back" },
                        )
                    }
                    Text("Custom amount", modifier = Modifier.padding(horizontal = 48.dp), style = MaterialTheme.typography.titleLarge)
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
                        color = if (amount > 5000) colors.error else colors.primary,
                        maxLines = 1,
                        autoSize = TextAutoSize.StepBased(32.sp, 96.sp),
                    )
                    Text(
                        text = if (amount > 5000) "Maximum 5000 $suffix" else suffix,
                        style = MaterialTheme.typography.headlineSmall,
                        color = if (amount > 5000) colors.error else colors.onSurfaceVariant,
                    )
                }
                NumericKeypad(keyHeight = keyHeight) { key ->
                    amount = when (key) {
                        "Clear" -> 0
                        "⌫" -> amount / 10
                        else -> if (amount < 1000) amount * 10 + key.toInt() else amount
                    }
                }
                Spacer(Modifier.height(20.dp))
                Button(
                    onClick = { onConfirm(inputToMl(amount, unit)) },
                    enabled = valid,
                    modifier = Modifier.fillMaxWidth().height(56.dp),
                ) {
                    Text("Add water", style = MaterialTheme.typography.titleMedium)
                }
            }
        }
    }
}
