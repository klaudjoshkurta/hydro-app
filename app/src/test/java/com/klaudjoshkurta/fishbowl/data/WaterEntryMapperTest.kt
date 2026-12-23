package com.klaudjoshkurta.fishbowl.data

import com.klaudjoshkurta.fishbowl.data.local.WaterEntryEntity
import com.klaudjoshkurta.fishbowl.data.mapper.toDomain
import com.klaudjoshkurta.fishbowl.data.mapper.toEntity
import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class WaterEntryMapperTest {

    @Test
    fun containerRoundTrips() {
        val entry = WaterEntry(id = 7, amountMl = 350, timestampMillis = 99L, container = DrinkContainer.MUG)
        assertEquals("MUG", entry.toEntity().container)
        assertEquals(entry, entry.toEntity().toDomain())
    }

    @Test
    fun photoIdSurvivesHistoryEdits() {
        val drink = WaterEntry(12, 340, 99L, customContainerId = "340_123")
        val edited = drink.toEntity().toDomain().copy(amountMl = 250)
        assertEquals("photo:340_123", edited.toEntity().container)
        assertEquals(edited, edited.toEntity().toDomain())
    }

    @Test
    fun customAndUnknownContainersMapToNull() {
        assertNull(WaterEntry(amountMl = 1, timestampMillis = 1).toEntity().container)
        assertNull(WaterEntryEntity(amountMl = 1, timestampMillis = 1, container = "BUCKET").toDomain().container)
    }
}
