package com.klaudjoshkurta.fishbowl.ui.history

import com.klaudjoshkurta.fishbowl.ui.components.FishbowlButton
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlTextButton
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import android.text.format.DateFormat
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlDialog
import com.klaudjoshkurta.fishbowl.utils.label
import java.util.Calendar
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlSizes
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import com.klaudjoshkurta.fishbowl.ui.preview.FishbowlPreview
import com.klaudjoshkurta.fishbowl.ui.preview.PreviewSurface
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditIntakeDialog(
    drink: IntakeEntry,
    onDismiss: () -> Unit,
    onCommit: (IntakeEntry?) -> Unit,
) {
    val context = LocalContext.current
    val feedback = rememberFishbowlFeedback()
    var amount by rememberSaveable { mutableStateOf(drink.amountMl.toString()) }
    val ml = amount.toIntOrNull() ?: 0
    val valid = ml in 1..5000
    val original = remember(drink) { Calendar.getInstance().apply { timeInMillis = drink.timeMillis } }
    val time = rememberTimePickerState(
        initialHour = original.get(Calendar.HOUR_OF_DAY),
        initialMinute = original.get(Calendar.MINUTE),
        is24Hour = DateFormat.is24HourFormat(context),
    )
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    FishbowlDialog(
        page = confirmDelete,
        onDismissRequest = { if (confirmDelete) confirmDelete = false else onDismiss() },
    ) { closeThen ->
        if (confirmDelete) {
            DeleteConfirmation(
                drink = drink,
                onCancel = { closeThen { confirmDelete = false } },
                onDelete = {
                    feedback.tap()
                    closeThen { onCommit(null) }
                },
            )
            return@FishbowlDialog
        }
        Surface(
            modifier = Modifier.widthIn(max = FishbowlSizes.editIntakeMaxWidth).fillMaxWidth().padding(Space.x4),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(Space.x5)) {
                Text(stringResource(R.string.edit_drink), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(Space.x5))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { input -> if (input.all { it in '0'..'9' }) amount = input },
                    label = {
                        Text(
                            drink.container?.label()
                                ?: stringResource(
                                    if (drink.customContainerId != null) R.string.my_container else R.string.custom_amount,
                                ),
                        )
                    },
                    suffix = { Text("ml") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    singleLine = true,
                    isError = !valid,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
                )
                if (!valid) {
                    Text(stringResource(R.string.amount_error), color = MaterialTheme.colorScheme.error)
                }
                Spacer(Modifier.height(Space.x5))
                Text(stringResource(R.string.time), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(Space.x2))
                TimeInput(state = time, modifier = Modifier.align(Alignment.CenterHorizontally))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    FishbowlTextButton(onClick = {
                        feedback.tap()
                        closeThen { confirmDelete = true }
                    }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
                    Spacer(Modifier.weight(1f))
                    FishbowlTextButton(onClick = { closeThen(onDismiss) }) { Text(stringResource(R.string.cancel)) }
                    FishbowlButton(
                        enabled = valid,
                        onClick = {
                            feedback.tap()
                            val updated = (original.clone() as Calendar).apply {
                                set(Calendar.HOUR_OF_DAY, time.hour)
                                set(Calendar.MINUTE, time.minute)
                            }
                            val result = drink.copy(amountMl = ml, timeMillis = updated.timeInMillis)
                            closeThen { onCommit(result) }
                        },
                    ) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
}

@Composable
private fun DeleteConfirmation(drink: IntakeEntry, onCancel: () -> Unit, onDelete: () -> Unit) {
    val logged = DateFormat.getTimeFormat(LocalContext.current).format(drink.timeMillis)
    Surface(
        modifier = Modifier.widthIn(max = FishbowlSizes.deleteIntakeMaxWidth).fillMaxWidth().padding(Space.x5),
        shape = MaterialTheme.shapes.extraLarge,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Column(Modifier.verticalScroll(rememberScrollState()).padding(Space.x6)) {
            Text(stringResource(R.string.delete_drink), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(Space.x4))
            Text(
                stringResource(R.string.delete_drink_detail, drink.amountMl, logged),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Spacer(Modifier.height(Space.x5))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                FishbowlTextButton(onClick = onCancel) { Text(stringResource(R.string.cancel)) }
                FishbowlTextButton(onClick = onDelete) {
                    Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }
}

private val sampleDrink: IntakeEntry
    get() = IntakeEntry(250, DrinkContainer.GLASS, timeMillis = 1_752_828_000_000L)

@FishbowlPreview
@Composable
private fun EditIntakeDialogPreview() {
    PreviewSurface {
        EditIntakeDialog(sampleDrink, onDismiss = {}, onCommit = {})
    }
}

@FishbowlPreview
@Composable
private fun DeleteConfirmationPreview() {
    PreviewSurface {
        DeleteConfirmation(sampleDrink, onCancel = {}, onDelete = {})
    }
}
