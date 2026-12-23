package com.klaudjoshkurta.fishbowl.ui.home

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.produceState
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.UUID

// Encoding capacity in the filename keeps the sticker and its metadata in one atomic write.
data class PhotoContainer(val id: String, val amountMl: Int) {
    companion object {
        private val pattern = Regex("[0-9]{1,4}_[0-9a-f-]{36}")
        fun parse(id: String): PhotoContainer? {
            if (!pattern.matches(id)) return null
            val amount = id.substringBefore('_').toInt()
            return if (amount in 1..5000) PhotoContainer(id, amount) else null
        }
    }
}

private val stickers = LruCache<String, ImageBitmap>(8)
private fun directory(context: Context) = File(context.filesDir, "containers")

internal suspend fun savedContainers(context: Context) = withContext(Dispatchers.IO) {
    directory(context).listFiles().orEmpty().filter { it.extension == "png" }
        .sortedByDescending { it.lastModified() }.mapNotNull { PhotoContainer.parse(it.nameWithoutExtension) }
}

internal suspend fun saveContainer(context: Context, amount: Int, image: ImageBitmap) = withContext(Dispatchers.IO) {
    require(amount in 1..5000)
    val item = PhotoContainer("${amount}_${UUID.randomUUID()}", amount)
    val dir = directory(context).apply { mkdirs() }
    val temp = File(dir, "${item.id}.tmp")
    try {
        temp.outputStream().use { check(image.asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)) }
        check(temp.renameTo(File(dir, "${item.id}.png")))
        stickers.put(item.id, image)
        item
    } finally {
        temp.delete()
    }
}

@Composable
internal fun rememberContainerSticker(id: String): ImageBitmap? {
    val context = LocalContext.current.applicationContext
    return key(id) {
        produceState(stickers.get(id)) {
            if (value == null && PhotoContainer.parse(id) != null) {
                value = withContext(Dispatchers.IO) {
                    BitmapFactory.decodeFile(File(directory(context), "$id.png").path)
                        ?.asImageBitmap()?.also { stickers.put(id, it) }
                }
            }
        }.value
    }
}
