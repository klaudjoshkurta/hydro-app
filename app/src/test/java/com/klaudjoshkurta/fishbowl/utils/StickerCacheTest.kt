package com.klaudjoshkurta.fishbowl.utils

import com.klaudjoshkurta.fishbowl.ui.theme.StickerPixels
import java.util.concurrent.CountDownLatch
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertSame
import org.junit.Test

class StickerCacheTest {
    private val cache = RenderCache<StickerRequest, ByteArray>(8) { it.size }
    private val icon = StickerRequest(1, 120, StickerPixels(2f, 3f, 1f))

    @Test
    fun identicalRequestsReusePixelsButDifferentArtworkAndFinishesDoNot() {
        val pixels = ByteArray(4)
        cache.getOrRender(icon) { pixels }
        assertSame(pixels, cache.getOrRender(icon.copy()) { error("Repeated render") })
        assertNull(cache[icon.copy(drawableRes = 2)])
        assertNull(cache[icon.copy(targetSizePx = 240)])
        assertNull(cache[icon.copy(finish = icon.finish.copy(blur = 5f))])
    }

    @Test
    fun byteBudgetEvictsLeastRecentlyUsedAndBypassesOversizedResults() {
        val second = icon.copy(drawableRes = 2)
        val third = icon.copy(drawableRes = 3)
        val pixels = cache.getOrRender(icon) { ByteArray(4) }
        cache.getOrRender(second) { ByteArray(3) }
        assertSame(pixels, cache[icon])
        cache.getOrRender(third) { ByteArray(4) }
        assertNull(cache[second])
        val oversized = ByteArray(9)
        assertSame(oversized, cache.getOrRender(second) { oversized })
        assertNull(cache[second])
        assertSame(pixels, cache[icon])
    }

    @Test
    fun simultaneousRequestsRenderOnce() {
        val pool = Executors.newFixedThreadPool(2)
        val ready = CountDownLatch(2)
        val renders = AtomicInteger()
        try {
            val requests = List(2) {
                pool.submit<ByteArray?> {
                    ready.countDown()
                    check(ready.await(5, TimeUnit.SECONDS))
                    cache.getOrRender(icon) {
                        renders.incrementAndGet()
                        ByteArray(4)
                    }
                }
            }
            assertSame(requests.first().get(5, TimeUnit.SECONDS), requests.last().get(5, TimeUnit.SECONDS))
            assertEquals(1, renders.get())
        } finally {
            pool.shutdownNow()
        }
    }

    @Test
    fun clearingDuringRenderDoesNotRepopulateCacheOrDiscardVisiblePixels() {
        val other = icon.copy(drawableRes = 2)
        cache.getOrRender(other) { ByteArray(2) }
        val pixels = ByteArray(4)
        assertSame(pixels, cache.getOrRender(icon) {
            cache.clear()
            pixels
        })
        assertNull(cache[other])
        assertNull(cache[icon])
        assertNull(cache.getOrRender(icon) { null })
        assertSame(pixels, cache.getOrRender(icon) { pixels })
    }
}
