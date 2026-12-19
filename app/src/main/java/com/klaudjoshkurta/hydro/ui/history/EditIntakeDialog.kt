package com.klaudjoshkurta.hydro.ui.history

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.klaudjoshkurta.hydro.utils.label
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun EditIntakeDialog(
    drink: IntakeEntry,
    onDismiss: () -> Unit,
    onCommit: (IntakeEntry?) -> Unit,
) {
    val context = LocalContext.current
    val feedback = LocalHapticFeedback.current
    fun tap() = feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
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
    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(stringResource(R.string.delete_drink)) },
            text = {
                val logged = DateFormat.getTimeFormat(context).format(drink.timeMillis)
                Text(stringResource(R.string.delete_drink_detail, drink.amountMl, logged))
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(stringResource(R.string.cancel)) } },
            confirmButton = {
                TextButton(onClick = {
                    tap()
                    onCommit(null)
                }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
            },
        )
        return
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.widthIn(max = 420.dp).fillMaxWidth().padding(16.dp),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surface,
        ) {
            Column(Modifier.verticalScroll(rememberScrollState()).padding(20.dp)) {
                Text(stringResource(R.string.edit_drink), style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(20.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { input -> if (input.all { it in '0'..'9' }) amount = input },
                    label = { Text(drink.container?.label() ?: stringResource(R.string.custom_amount)) },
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
                Spacer(Modifier.height(20.dp))
                Text(stringResource(R.string.time), style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                TimeInput(state = time, modifier = Modifier.align(Alignment.CenterHorizontally))
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = {
                        tap()
                        confirmDelete = true
                    }) { Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error) }
                    Spacer(Modifier.weight(1f))
                    TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
                    Button(
                        enabled = valid,
                        onClick = {
                            tap()
                            val updated = (original.clone() as Calendar).apply {
                                set(Calendar.HOUR_OF_DAY, time.hour)
                                set(Calendar.MINUTE, time.minute)
                            }
                            onCommit(drink.copy(amountMl = ml, timeMillis = updated.timeInMillis))
                        },
                    ) { Text(stringResource(R.string.save)) }
                }
            }
        }
    }
}
