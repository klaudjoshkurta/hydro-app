package com.klaudjoshkurta.fishbowl.ui.home

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.ui.components.*
import com.klaudjoshkurta.fishbowl.ui.theme.FishbowlStickers
import com.klaudjoshkurta.fishbowl.ui.theme.Space
import com.klaudjoshkurta.fishbowl.utils.SubjectModelStatus
import com.klaudjoshkurta.fishbowl.utils.stickerPop
import kotlin.math.roundToInt

@Composable
internal fun ContainerEditor(model: ContainerViewModel) {
    val camera = rememberLauncherForActivityResult(TakePicture(), model::captured)
    val feedback = rememberFishbowlFeedback()
    var amount by rememberSaveable { mutableStateOf("") }
    val capacity = amount.toIntOrNull() ?: 0
    fun takePhoto() {
        feedback.tap()
        try {
            camera.launch(model.captureUri())
        } catch (_: Exception) {
            model.cameraFailed()
        }
    }

    FishbowlBottomSheet(
        onDismissRequest = { model.edit(show = false) },
        sheetGesturesEnabled = !model.busy,
    ) {
        Column(
            Modifier.fillMaxWidth().imePadding().verticalScroll(rememberScrollState())
                .padding(horizontal = Space.x6).padding(bottom = Space.x6),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Space.x3),
        ) {
            val sticker = model.preview
            val modelStatus = model.modelStatus
            Text(stringResource(R.string.new_container), style = MaterialTheme.typography.headlineSmall)
            if (model.busy) {
                if ((sticker == null) && (modelStatus is SubjectModelStatus.Downloading)) {
                    ModelDownloadProgress(modelStatus.progress)
                } else {
                    CircularProgressIndicator()
                    Text(
                        stringResource(
                            if (sticker == null) R.string.creating_sticker else R.string.saving_container,
                        ),
                    )
                }
                return@Column
            }
            model.error?.let {
                Text(
                    stringResource(it),
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center,
                )
            }
            if (model.error == R.string.container_model) {
                FishbowlButton(
                    onClick = { feedback.tap(); model.retry() },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.retry_container))
                }
                FishbowlTextButton(onClick = ::takePhoto) { Text(stringResource(R.string.retake)) }
            } else if (sticker == null) {
                Text(stringResource(R.string.container_framing), textAlign = TextAlign.Center)
                Text(
                    stringResource(R.string.local_processing),
                    style = MaterialTheme.typography.bodyMedium,
                    textAlign = TextAlign.Center,
                )
                (modelStatus as? SubjectModelStatus.Downloading)?.let {
                    ModelDownloadProgress(it.progress)
                }
                FishbowlButton(onClick = ::takePhoto, modifier = Modifier.fillMaxWidth()) {
                    Text(stringResource(R.string.take_container_photo))
                }
            } else {
                Image(
                    sticker,
                    stringResource(R.string.sticker_preview),
                    Modifier.size(FishbowlStickers.containerPreviewSize).stickerPop(),
                )
                var complete by remember(sticker) { mutableStateOf(value = false) }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = complete, onCheckedChange = { complete = it })
                    Text(stringResource(R.string.container_complete))
                }
                OutlinedTextField(
                    value = amount,
                    onValueChange = { value ->
                        if ((value.length <= 5) && value.all(Char::isDigit)) amount = value
                    },
                    modifier = Modifier.fillMaxWidth(),
                    label = { Text(stringResource(R.string.capacity)) },
                    suffix = { Text("ml") },
                    singleLine = true,
                    isError = amount.isNotEmpty() && capacity !in 1..5000,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                )
                FishbowlButton(
                    onClick = { feedback.tap(); model.save(capacity) },
                    enabled = complete && capacity in 1..5000,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(stringResource(R.string.save_container))
                }
                FishbowlTextButton(onClick = ::takePhoto) { Text(stringResource(R.string.retake)) }
            }
        }
    }
}

@Composable
private fun ModelDownloadProgress(progress: Float?) {
    Text(
        stringResource(R.string.downloading_container_model),
        style = MaterialTheme.typography.bodyMedium,
        textAlign = TextAlign.Center,
    )
    if (progress != null) {
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth(),
        )
        Text(
            "${(progress * 100).roundToInt()}%",
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    } else {
        LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }
}
