package com.klaudjoshkurta.hydro.ui.profile

import com.klaudjoshkurta.hydro.ui.components.HydroButton
import com.klaudjoshkurta.hydro.ui.components.HydroTextButton
import com.klaudjoshkurta.hydro.ui.components.HydroOutlinedButton
import com.klaudjoshkurta.hydro.ui.components.PressBounce
import com.klaudjoshkurta.hydro.ui.components.HydroBottomSheet

import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.hydro.R
import android.app.Application
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts.PickVisualMedia
import androidx.activity.result.contract.ActivityResultContracts.TakePicture
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.core.content.FileProvider
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.klaudjoshkurta.hydro.utils.selfieSticker
import com.klaudjoshkurta.hydro.utils.stickerPop
import com.klaudjoshkurta.hydro.utils.decodePortrait
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Keep bitmaps in memory across configuration changes, never in the saved-state Bundle.
internal class ProfilePhoto(val sticker: ImageBitmap, private val frame: PortraitCrop) {
    fun editCrop() = frame.copyForEditing()
}

internal class AvatarState(initial: ProfilePhoto? = null) : ViewModel() {
    var photo by mutableStateOf(initial)
    var preview by mutableStateOf<ImageBitmap?>(null)
    var error by mutableStateOf<Int?>(null)
    var loading by mutableStateOf(false)
    var crop by mutableStateOf<PortraitCrop?>(null)

    fun load(app: Application, uri: Uri, capture: File? = null) {
        loading = true
        error = null
        viewModelScope.launch {
            try {
                crop = withContext(Dispatchers.IO) {
                    PortraitCrop(decodePortrait(app.contentResolver, uri))
                }
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = R.string.photo_open_failed
            } finally {
                capture?.delete()
                loading = false
            }
        }
    }

    fun createSticker() {
        val frame = crop ?: return
        loading = true
        error = null
        viewModelScope.launch {
            try {
                preview = withContext(Dispatchers.Default) { selfieSticker(frame.bitmap()) }
                if (preview == null) error = R.string.photo_no_person
            } catch (cancelled: CancellationException) {
                throw cancelled
            } catch (_: Exception) {
                error = R.string.sticker_failed
            } finally {
                loading = false
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun AvatarEditor(name: String, color: AvatarColor, state: AvatarState) {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val feedback = LocalHapticFeedback.current
    val focus = LocalFocusManager.current
    var open by rememberSaveable { mutableStateOf(false) }
    var captureName by rememberSaveable { mutableStateOf<String?>(null) }
    val directory = File(context.cacheDir, "selfies")
    fun uri(file: File) = FileProvider.getUriForFile(context, "${context.packageName}.selfies", file)
    fun tap() = feedback.performHapticFeedback(HapticFeedbackType.VirtualKey)
    fun dismiss() {
        if (state.loading) return
        state.preview = null
        state.crop = null
        state.error = null
        open = false
    }
    val camera = rememberLauncherForActivityResult(TakePicture()) { success ->
        val file = captureName?.let { File(directory, it) }
        captureName = null
        if (success && file != null) state.load(app, uri(file), file) else file?.delete()
    }
    val gallery = rememberLauncherForActivityResult(PickVisualMedia()) { photo ->
        if (photo != null) state.load(app, photo)
    }
    fun takePhoto() {
        tap()
        try {
            directory.mkdirs()
            val file = File.createTempFile("capture-", ".jpg", directory)
            captureName = file.name
            camera.launch(uri(file))
        } catch (_: Exception) {
            captureName?.let { File(directory, it).delete() }
            captureName = null
            state.error = R.string.camera_unavailable
        }
    }
    Column(
        Modifier.clickable(interactionSource = null, indication = PressBounce, role = Role.Button) {
            tap()
            focus.clearFocus()
            open = true
        },
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        ProfileAvatar(name, color, state.photo?.sticker)
        Spacer(Modifier.height(8.dp))
        Text(if (state.photo == null) stringResource(R.string.add_photo) else stringResource(R.string.change_photo),
            color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelLarge)
    }
    if (!open) return
    HydroBottomSheet(
        onDismissRequest = ::dismiss,
        sheetGesturesEnabled = !state.loading && state.crop == null,
    ) { closeThen ->
        Column(
            Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp).padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            val preview = state.preview
            val crop = state.crop
            Text(if (crop != null && preview == null) stringResource(R.string.frame_photo) else stringResource(R.string.profile_sticker),
                style = MaterialTheme.typography.headlineSmall)
            when {
                state.loading -> {
                    CircularProgressIndicator()
                    Text(if (crop == null) stringResource(R.string.opening_photo) else stringResource(R.string.creating_sticker))
                }
                preview != null && crop != null -> {
                    Image(preview, stringResource(R.string.sticker_preview), Modifier.size(240.dp).stickerPop())
                    HydroButton(onClick = {
                        tap()
                        closeThen {
                            state.photo = ProfilePhoto(preview, crop)
                            dismiss()
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.use_sticker)) }
                    HydroTextButton(onClick = {
                        tap()
                        state.preview = null
                    }) { Text(stringResource(R.string.adjust_photo)) }
                }
                crop != null -> {
                    CropControls(crop)
                    state.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                    HydroButton(onClick = {
                        tap()
                        state.createSticker()
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.create_sticker)) }
                    HydroTextButton(onClick = {
                        tap()
                        state.crop = null
                        state.error = null
                    }) { Text(stringResource(R.string.choose_another)) }
                }
                else -> {
                    state.error?.let { Text(stringResource(it), color = MaterialTheme.colorScheme.error) }
                    Text(stringResource(R.string.local_processing), style = MaterialTheme.typography.bodyMedium)
                    state.photo?.let { photo ->
                        HydroButton(onClick = {
                            tap()
                            state.error = null
                            state.crop = photo.editCrop()
                        }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.adjust_crop)) }
                    }
                    HydroButton(onClick = ::takePhoto, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.take_selfie)) }
                    HydroOutlinedButton(onClick = {
                        tap()
                        try {
                            gallery.launch(PickVisualMediaRequest(PickVisualMedia.ImageOnly))
                        } catch (_: Exception) {
                            state.error = R.string.picker_failed
                        }
                    }, modifier = Modifier.fillMaxWidth()) { Text(stringResource(R.string.choose_gallery)) }
                    HydroTextButton(onClick = {
                        tap()
                        closeThen {
                            state.photo = null
                            dismiss()
                        }
                    }) { Text(stringResource(R.string.use_initials)) }
                }
            }
        }
    }
}
