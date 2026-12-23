package com.klaudjoshkurta.fishbowl.ui.home

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.core.content.FileProvider
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.mlkit.common.MlKitException
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.data.local.WaterEntryDao
import com.klaudjoshkurta.fishbowl.utils.ContainerStickerResult
import com.klaudjoshkurta.fishbowl.utils.SubjectModelStatus
import com.klaudjoshkurta.fishbowl.utils.containerSticker
import com.klaudjoshkurta.fishbowl.utils.createContainerSegmenter
import com.klaudjoshkurta.fishbowl.utils.decodeContainer
import com.klaudjoshkurta.fishbowl.utils.ensureSubjectSegmenterReady
import com.google.mlkit.vision.segmentation.subject.SubjectSegmenter
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*
import java.io.File
import java.util.concurrent.ExecutionException
import javax.inject.Inject

internal data class ContainerLibrary(
    val photos: List<PhotoContainer> = emptyList(),
    val last: String? = null,
    val focus: String? = null,
)

@HiltViewModel
internal class ContainerViewModel @Inject constructor(
    @ApplicationContext private val context: Context,
    private val saved: SavedStateHandle,
    dao: WaterEntryDao,
) : ViewModel() {
    private val photos = MutableStateFlow<List<PhotoContainer>?>(null)
    private val focus = MutableStateFlow<String?>(null)
    val library = combine(photos.filterNotNull(), dao.observeLastContainer(), focus) { items, last, selected ->
        ContainerLibrary(items, last, selected)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val editing = saved.getStateFlow("editingContainer", initialValue = false)
    var preview by mutableStateOf<ImageBitmap?>(null)
        private set
    var error by mutableStateOf<Int?>(null)
        private set
    var busy by mutableStateOf(value = false)
        private set
    var modelStatus by mutableStateOf<SubjectModelStatus?>(null)
        private set
    private var retryPhoto: Bitmap? = null
    private var work: Job? = null
    private var modelJob: Job? = null
    private var segmenter: SubjectSegmenter? = null
    private val captureDir get() = File(context.cacheDir, "containers")

    init {
        viewModelScope.launch { photos.value = savedContainers(context) }
        viewModelScope.launch(Dispatchers.IO) {
            val active = saved.get<String>("capture")
            captureDir.listFiles().orEmpty()
                .filter { it.name != active }
                .forEach { it.delete() }
        }
        if (editing.value) prepareModel()
    }

    private fun activeSegmenter(): SubjectSegmenter =
        segmenter ?: createContainerSegmenter().also { segmenter = it }

    private fun releaseSegmenter() {
        segmenter?.close()
        segmenter = null
    }

    override fun onCleared() {
        releaseSegmenter()
    }

    fun edit(show: Boolean) {
        work?.cancel()
        modelJob?.cancel()
        retryPhoto = null
        busy = false
        error = null
        preview = null
        saved["editingContainer"] = show
        if (show) {
            prepareModel()
        } else {
            releaseSegmenter()
        }
    }

    fun clearFocus() { focus.value = null }

    fun captureUri(): android.net.Uri {
        val file = File.createTempFile("container-", ".jpg", captureDir.apply { mkdirs() })
        saved["capture"] = file.name
        return FileProvider.getUriForFile(context, "${context.packageName}.containers", file)
    }

    fun cameraFailed() {
        captured(false)
        error = R.string.camera_unavailable
    }

    fun captured(success: Boolean) {
        val file = File(captureDir, saved.remove<String>("capture") ?: return)
        if (!success) {
            file.delete()
            return
        }
        process {
            withContext(Dispatchers.IO) {
                try {
                    decodeContainer(context.contentResolver, android.net.Uri.fromFile(file))
                } finally {
                    file.delete()
                }
            }
        }
    }

    fun retry() {
        val bitmap = retryPhoto ?: return
        modelStatus = null
        process { bitmap }
    }

    private fun prepareModel() {
        if ((modelStatus is SubjectModelStatus.Ready) || (modelJob?.isActive == true)) return
        val client = activeSegmenter()
        modelJob = viewModelScope.launch {
            ensureSubjectSegmenterReady(context, client).collect { status ->
                modelStatus = status
            }
        }
    }

    private suspend fun awaitModelReady(client: SubjectSegmenter): Boolean {
        if (modelStatus is SubjectModelStatus.Ready) return true
        var ready = false
        ensureSubjectSegmenterReady(context, client).collect { status ->
            modelStatus = status
            if (status is SubjectModelStatus.Ready) ready = true
        }
        return ready
    }

    private suspend fun segmentWithModelRetry(
        bitmap: Bitmap,
        client: SubjectSegmenter,
    ): ContainerStickerResult = try {
        containerSticker(bitmap, client)
    } catch (e: MlKitException) {
        if (e.errorCode != MlKitException.UNAVAILABLE) throw e
        modelStatus = null
        if (!awaitModelReady(client)) throw e
        containerSticker(bitmap, client)
    }

    private fun process(load: suspend () -> Bitmap) {
        work?.cancel()
        modelJob?.cancel()
        busy = true
        error = null
        preview = null
        retryPhoto = null
        val client = activeSegmenter()
        work = viewModelScope.launch {
            try {
                val bitmap = load()
                retryPhoto = bitmap
                if (!awaitModelReady(client)) {
                    error = R.string.container_model
                    return@launch
                }
                when (val result = segmentWithModelRetry(bitmap, client)) {
                    is ContainerStickerResult.Success -> preview = result.sticker
                    ContainerStickerResult.IncompleteFrame -> error = R.string.container_incomplete
                    ContainerStickerResult.NotAContainer -> error = R.string.container_not_recognized
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val cause = if (e is ExecutionException) e.cause else e
                if ((cause is MlKitException) && (cause.errorCode == MlKitException.UNAVAILABLE)) {
                    modelStatus = SubjectModelStatus.Unavailable
                    error = R.string.container_model
                } else {
                    error = R.string.sticker_failed
                }
            } finally {
                if (isActive) {
                    if (error != R.string.container_model) retryPhoto = null
                    busy = false
                }
            }
        }
    }

    fun save(amount: Int) {
        val sticker = preview ?: return
        if (busy || amount !in 1..5000) return
        busy = true
        work = viewModelScope.launch {
            try {
                val item = saveContainer(context, amount, sticker)
                photos.value = listOf(item) + photos.value.orEmpty()
                focus.value = item.id
                library.first { it?.focus == item.id }
                preview = null
                saved["editingContainer"] = false
            } catch (e: CancellationException) {
                throw e
            } catch (_: Exception) {
                error = R.string.container_save_failed
            } finally {
                busy = false
            }
        }
    }
}
