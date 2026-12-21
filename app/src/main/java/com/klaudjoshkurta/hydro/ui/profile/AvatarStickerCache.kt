package com.klaudjoshkurta.hydro.ui.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.klaudjoshkurta.hydro.domain.usecases.ClearAvatarStickerUseCase
import com.klaudjoshkurta.hydro.domain.usecases.LoadAvatarStickerUseCase
import com.klaudjoshkurta.hydro.domain.usecases.SaveAvatarStickerUseCase
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Keeps the decoded avatar sticker in memory, so screens share one bitmap and keep the crop
 * frame for the rest of the session. The PNG on disk is the source of truth across launches.
 */
@Singleton
internal class AvatarStickerCache @Inject constructor(
    private val saveSticker: SaveAvatarStickerUseCase,
    private val clearSticker: ClearAvatarStickerUseCase,
    private val loadSticker: LoadAvatarStickerUseCase,
) {
    private data class Entry(val path: String, val photo: ProfilePhoto)

    private val entry = MutableStateFlow<Entry?>(null)

    /** Changes whenever the cached sticker is replaced, so observers can resolve it again. */
    val version: StateFlow<Any?> = entry.asStateFlow()

    /** The sticker saved at [path], decoded from disk unless it is already in memory. */
    suspend fun photoFor(path: String?): ProfilePhoto? {
        if (path == null) return null
        val snapshot = entry.value
        if (snapshot?.path == path) return snapshot.photo
        val photo = try {
            val png = loadSticker(path) ?: return null
            withContext(Dispatchers.Default) {
                BitmapFactory.decodeByteArray(png, 0, png.size)?.asImageBitmap()
            }?.let { ProfilePhoto(it, frame = null) }
        } catch (cancelled: CancellationException) {
            throw cancelled
        } catch (_: Exception) {
            null
        } ?: return null
        // Don't replace a sticker that was saved while this one was being read.
        if (entry.compareAndSet(snapshot, Entry(path, photo))) return photo
        return entry.value?.takeIf { it.path == path }?.photo ?: photo
    }

    /** Saves [photo] to disk, or deletes the saved sticker when it is null. */
    suspend fun save(photo: ProfilePhoto?) {
        if (photo == null) {
            clearSticker()
            entry.value = null
            return
        }
        val png = withContext(Dispatchers.Default) {
            ByteArrayOutputStream().use { stream ->
                photo.sticker.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, stream)
                stream.toByteArray()
            }
        }
        val path = saveSticker(png)
        entry.value = Entry(path, photo)
    }
}
