package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import javax.inject.Inject

class UpdateWaterEntryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke(entry: WaterEntry) {
        require(entry.id > 0L) { "Only saved entries can be updated." }
        require(entry.amountMl in MIN_AMOUNT_ML..MAX_AMOUNT_ML) {
            "Water amount must be between $MIN_AMOUNT_ML and $MAX_AMOUNT_ML ml."
        }
        waterRepository.updateEntry(entry)
    }

    companion object {
        const val MIN_AMOUNT_ML = 1
        const val MAX_AMOUNT_ML = 5000
    }
}
