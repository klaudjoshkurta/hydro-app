package com.klaudjoshkurta.fishbowl.utils

import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Rect
import androidx.core.graphics.createBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.klaudjoshkurta.fishbowl.R
import kotlinx.coroutines.flow.last
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ContainerStickerInstrumentedTest {

    @Test
    fun subjectSegmenterReadyAndCreatesStickerForCenteredContainers() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        createContainerSegmenter().use { segmenter ->
            val status = ensureSubjectSegmenterReady(context, segmenter).last()
            assertEquals(SubjectModelStatus.Ready, status)

            for (drawable in listOf(
                R.drawable.container_mug_350ml_12oz,
                R.drawable.container_water_bottle_500ml_17oz,
                R.drawable.container_glass_250ml_8oz,
            )) {
                val artwork = BitmapFactory.decodeResource(context.resources, drawable)
                val photo = createBitmap(720, 960)
                try {
                    val canvas = Canvas(photo)
                    canvas.drawColor(Color.WHITE)
                    val dstSize = 420
                    val left = (photo.width - dstSize) / 2
                    val top = (photo.height - dstSize) / 2
                    canvas.drawBitmap(artwork, null, Rect(left, top, left + dstSize, top + dstSize), null)

                    val result = containerSticker(photo, segmenter)
                    assertTrue(
                        "Expected Success for drawable $drawable, got $result",
                        result is ContainerStickerResult.Success,
                    )
                    val sticker = (result as ContainerStickerResult.Success).sticker
                    assertTrue(sticker.width > 0 && sticker.height > 0)
                } finally {
                    artwork.recycle()
                    photo.recycle()
                }
            }
        }
    }

    @Test
    fun rejectsBlankFrameAsIncomplete() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val blank = createBitmap(600, 800)
        try {
            Canvas(blank).drawColor(Color.WHITE)
            createContainerSegmenter().use { segmenter ->
                val status = ensureSubjectSegmenterReady(context, segmenter).last()
                assertEquals(SubjectModelStatus.Ready, status)

                val result = containerSticker(blank, segmenter)
                assertEquals(ContainerStickerResult.IncompleteFrame, result)
            }
        } finally {
            blank.recycle()
        }
    }
}
