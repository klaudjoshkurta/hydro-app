package com.klaudjoshkurta.hydro.data.local

import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

/** Keeps the selfie sticker in app-private storage so it survives process death. */
@Singleton
class AvatarFileStore @Inject constructor(
    @ApplicationContext private val context: Context,
) {
    private val file: File get() = File(context.filesDir, FILE_NAME)

    /** Writes [png] atomically and returns the file's absolute path. */
    suspend fun write(png: ByteArray): String = withContext(Dispatchers.IO) {
        val target = file
        val temp = File(target.parentFile, "$FILE_NAME.tmp")
        temp.writeBytes(png)
        if (!temp.renameTo(target)) {
            // renameTo can't replace an existing file on every filesystem.
            target.delete()
            if (!temp.renameTo(target)) {
                temp.delete()
                throw IOException("Could not save avatar sticker.")
            }
        }
        target.absolutePath
    }

    suspend fun read(path: String): ByteArray? = withContext(Dispatchers.IO) {
        File(path).takeIf { it.isFile }?.readBytes()
    }

    suspend fun delete() {
        withContext(Dispatchers.IO) { file.delete() }
    }

    private companion object {
        const val FILE_NAME = "avatar_sticker.png"
    }
}
