package com.klaudjoshkurta.fishbowl.ui.profile

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.stringResource
import com.klaudjoshkurta.fishbowl.R
import com.klaudjoshkurta.fishbowl.ui.components.FishbowlTextButton
import com.klaudjoshkurta.fishbowl.ui.components.rememberFishbowlFeedback
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.net.URL
import java.util.UUID
import javax.net.ssl.HttpsURLConnection

@Composable
internal fun AvatarEditor(name: String, color: AvatarColor, seed: String, onChange: (String) -> Unit) {
    val feedback = rememberFishbowlFeedback()
    ProfileAvatar(name, color, seed)
    FishbowlTextButton(onClick = {
        feedback.tap()
        onChange(UUID.randomUUID().toString())
    }) { Text(stringResource(R.string.shuffle_avatar)) }
}

private val avatars = LruCache<String, ImageBitmap>(8)

@Composable
internal fun rememberLorelei(seed: String): ImageBitmap? {
    if (LocalInspectionMode.current) return null
    val context = LocalContext.current.applicationContext
    return key(seed) {
        produceState(avatars.get(seed)) {
            if (value == null) value = withContext(Dispatchers.IO) {
                try {
                    loadAvatar(context.cacheDir, seed)?.asImageBitmap()?.also { avatars.put(seed, it) }
                } catch (_: IOException) {
                    null // Initials remain available offline.
                }
            }
        }.value
    }
}

// Only an opaque random seed goes to DiceBear. Keep a bounded disk cache for cold starts.
private fun loadAvatar(cache: File, seed: String): Bitmap? {
    if (!seed.matches(Regex("[A-Za-z0-9-]{1,64}"))) return null
    val dir = File(cache, "lorelei").apply { mkdirs() }
    val file = File(dir, "$seed.png")
    if (file.isFile) BitmapFactory.decodeFile(file.path)?.let { return it }
    val connection = URL("https://api.dicebear.com/11.x/lorelei/png?seed=$seed&size=256")
        .openConnection() as HttpsURLConnection
    val bitmap = try {
        connection.connectTimeout = 5000
        connection.readTimeout = 5000
        connection.inputStream.use { BitmapFactory.decodeStream(it) } ?: return null
    } finally {
        connection.disconnect()
    }
    try {
        file.outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        dir.listFiles()?.sortedByDescending { it.lastModified() }?.drop(12)?.forEach { it.delete() }
    } catch (_: IOException) {
        // A cache write failure should not hide a successful download.
    }
    return bitmap
}
