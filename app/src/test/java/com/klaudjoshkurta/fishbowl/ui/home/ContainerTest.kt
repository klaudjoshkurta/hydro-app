package com.klaudjoshkurta.fishbowl.ui.home

import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.ui.home.components.ContainerOption
import com.klaudjoshkurta.fishbowl.ui.home.components.containerOptions
import com.klaudjoshkurta.fishbowl.utils.CutoutBounds
import com.klaudjoshkurta.fishbowl.utils.DetectedLabel
import com.klaudjoshkurta.fishbowl.utils.applyConfidenceMask
import com.klaudjoshkurta.fishbowl.utils.cleanConfidenceAlpha
import com.klaudjoshkurta.fishbowl.utils.computeInstallProgress
import com.klaudjoshkurta.fishbowl.utils.fitsContainerFrame
import com.klaudjoshkurta.fishbowl.utils.isLikelyDrinkContainer
import org.junit.Assert.*
import org.junit.Test

class ContainerTest {
    @Test fun framingRequiresClearanceOnEverySide() {
        assertTrue(fitsContainerFrame(600, 800, 100, 40, 350, 720))
        assertFalse(fitsContainerFrame(600, 800, 0, 40, 350, 720))
        assertFalse(fitsContainerFrame(600, 800, 100, 5, 350, 720))
        assertFalse(fitsContainerFrame(600, 800, 250, 40, 350, 720))
        assertFalse(fitsContainerFrame(600, 800, 100, 80, 350, 720))
        assertFalse(fitsContainerFrame(600, 800, 100, 100, 15, 20))
    }

    @Test fun capacityAndIdRoundTrip() {
        val key = "350_03c7335f-ea1f-4437-a922-c3fb07db1d71"
        assertEquals(PhotoContainer(key, 350), PhotoContainer.parse(key))
        assertNull(PhotoContainer.parse("../$key"))
        assertNull(PhotoContainer.parse("5001_" + key.substringAfter('_')))
    }

    @Test fun lastUsedMovesToFrontWithoutDuplicatingOrLosingActions() {
        val photo = PhotoContainer("sample", 450)
        val library = ContainerLibrary(listOf(photo))
        val defaults = containerOptions(library)
        assertEquals(DrinkContainer.CUP.name, defaults.first().key)
        for (key in listOf("photo:sample", DrinkContainer.JUG.name)) {
            val ordered = containerOptions(library.copy(last = key))
            assertEquals(key, ordered.first().key)
            assertEquals(defaults.map { it.key }.sorted(), ordered.map { it.key }.sorted())
            assertEquals(listOf(ContainerOption.Amount, ContainerOption.Camera), ordered.takeLast(2))
        }
    }

    @Test fun installProgressClampsAndHandlesUnknownTotal() {
        assertNull(computeInstallProgress(0L, 0L))
        assertNull(computeInstallProgress(50L, -1L))
        assertEquals(0.5f, computeInstallProgress(500L, 1000L)!!, 0.0001f)
        assertEquals(1f, computeInstallProgress(1200L, 1000L)!!, 0.0001f)
        assertEquals(0f, computeInstallProgress(-10L, 1000L)!!, 0.0001f)
    }

    @Test fun confidenceMaskFeathersEdgesAndTrimsHalo() {
        assertEquals(0f, cleanConfidenceAlpha(0.2f), 0.0001f)
        assertEquals(0f, cleanConfidenceAlpha(0.4f), 0.0001f)
        assertEquals(0.5f, cleanConfidenceAlpha(0.6f), 0.0001f)
        assertEquals(1f, cleanConfidenceAlpha(0.8f), 0.0001f)
        assertEquals(1f, cleanConfidenceAlpha(1.0f), 0.0001f)

        // 4x4 image where only the inner 2x2 is solid foreground and outer border has faint halo.
        val pixels = IntArray(16) { 0xFF123456.toInt() }
        val confidences = floatArrayOf(
            0.1f, 0.2f, 0.3f, 0.1f,
            0.2f, 0.9f, 0.85f, 0.35f,
            0.1f, 0.8f, 0.95f, 0.2f,
            0.0f, 0.3f, 0.2f, 0.0f,
        )
        val bounds = applyConfidenceMask(pixels, 4, 4, confidences)
        assertEquals(CutoutBounds(left = 1, top = 1, width = 2, height = 2, solidPixels = 4), bounds)
        // Outer halo pixels should be fully transparent while RGB is preserved.
        assertEquals(0x00123456, pixels[0])
        assertEquals(0x00123456, pixels[7])
        // Solid foreground pixels stay opaque.
        assertEquals(0xFF123456.toInt(), pixels[5])
        assertEquals(0xFF123456.toInt(), pixels[10])
    }

    @Test fun confidenceMaskReturnsNullWhenNoSolidForeground() {
        val pixels = IntArray(4) { 0xFFFFFFFF.toInt() }
        val confidences = floatArrayOf(0.1f, 0.2f, 0.3f, 0.4f)
        assertNull(applyConfidenceMask(pixels, 2, 2, confidences))
    }

    @Test fun containerLabelValidationAcceptsDrinkwareAndRejectsNonContainers() {
        assertTrue(isLikelyDrinkContainer(listOf(DetectedLabel("Cup", 0.82f))))
        assertTrue(isLikelyDrinkContainer(listOf(DetectedLabel("Tableware", 0.61f), DetectedLabel("Person", 0.78f))))
        assertTrue(isLikelyDrinkContainer(listOf(DetectedLabel("Product", 0.75f))))
        assertTrue(isLikelyDrinkContainer(listOf(DetectedLabel("Smile", 0.68f), DetectedLabel("Toy", 0.64f))))
        assertTrue(isLikelyDrinkContainer(emptyList()))

        assertFalse(isLikelyDrinkContainer(listOf(DetectedLabel("Person", 0.91f), DetectedLabel("Smile", 0.85f))))
        assertFalse(isLikelyDrinkContainer(listOf(DetectedLabel("Dog", 0.88f))))
        assertFalse(isLikelyDrinkContainer(listOf(DetectedLabel("Keyboard", 0.78f))))
        assertFalse(isLikelyDrinkContainer(listOf(DetectedLabel("Shoe", 0.75f))))
    }
}
