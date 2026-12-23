package com.klaudjoshkurta.fishbowl.utils

import android.content.ComponentCallbacks2
import android.content.res.Configuration
import android.graphics.Bitmap
import androidx.collection.LruCache
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import kotlinx.coroutines.Dispatchers

internal val stickerDispatcher = Dispatchers.Default.limitedParallelism(2)

// Only finished bitmaps count toward the budget. Eviction drops our reference without
// recycling pixels that a visible Image or a preloaded picker may still be drawing.
internal class RenderCache<K : Any, V : Any>(budget: Int, private val bytes: (V) -> Int) {
    private val entries = object : LruCache<K, V>(budget) {
        override fun sizeOf(key: K, value: V) = bytes(value)
    }
    private val locks = Array(32) { Any() }
    private var generation = 0

    operator fun get(key: K): V? = entries[key]

    // Only workers wait for a matching render. UI lookups never acquire a render lock.
    fun getOrRender(key: K, render: () -> V?): V? {
        entries[key]?.let { return it }
        return synchronized(locks[key.hashCode() and locks.lastIndex]) {
            entries[key]?.let { return it }
            val started = synchronized(this) { generation }
            val result = render() ?: return null
            synchronized(this) {
                if (started == generation && bytes(result) <= entries.maxSize()) {
                    entries.put(key, result)
                }
            }
            result
        }
    }

    @Synchronized
    fun clear() {
        generation++
        entries.evictAll()
    }
}

internal typealias StickerCache = RenderCache<StickerRequest, Bitmap>
internal val LocalStickerCache = staticCompositionLocalOf<StickerCache?> { null }

@Composable
internal fun ProvideStickerCache(content: @Composable () -> Unit) {
    if (LocalInspectionMode.current) {
        content()
        return
    }
    val app = LocalContext.current.applicationContext
    // A new configuration can resolve the same resource ID to different artwork.
    val cache = remember(LocalConfiguration.current) {
        val budget = minOf(Runtime.getRuntime().maxMemory() / 8, 16L * 1024 * 1024)
        StickerCache(budget.toInt()) { it.allocationByteCount }
    }
    DisposableEffect(app, cache) {
        val callbacks = object : ComponentCallbacks2 {
            override fun onConfigurationChanged(newConfig: Configuration) = Unit
            override fun onTrimMemory(level: Int) = cache.clear()
            @Deprecated("Compatibility with older Android versions")
            override fun onLowMemory() = cache.clear()
        }
        app.registerComponentCallbacks(callbacks)
        onDispose { app.unregisterComponentCallbacks(callbacks) }
    }
    CompositionLocalProvider(LocalStickerCache provides cache, content = content)
}
