package com.klaudjoshkurta.fishbowl.utils

import org.junit.Assert.assertEquals
import org.junit.Test

class ArtworkDecoderTest {
    @Test
    fun fitsArtworkWithoutCroppingOrDistortingIt() {
        assertEquals(151 to 151, fittedSize(1254, 1254, 151))
        assertEquals(500 to 333, fittedSize(1536, 1024, 500))
        assertEquals(333 to 500, fittedSize(1024, 1536, 500))
        assertEquals(1 to 1, fittedSize(1536, 1, 1))
        assertEquals(96 to 96, fittedSize(24, 24, 96))
    }

    @Test
    fun legacySamplingUsesLargestPowerOfTwoThatKeepsEnoughPixels() {
        assertEquals(8, sampleSize(1254, 1254, 151))
        assertEquals(2, sampleSize(1254, 1254, 627))
        assertEquals(1, sampleSize(1254, 1254, 628))
        assertEquals(4, sampleSize(1024, 1536, 384))
        assertEquals(1, sampleSize(1254, 1254, 1600))
    }
}
