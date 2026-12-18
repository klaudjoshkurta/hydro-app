package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import javax.inject.Inject

class AddWaterEntryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke(amountMl: Int) {
        require(amountMl > 0) { "Water amount must be positive." }
        waterRepository.addEntry(
            amountMl = amountMl,
            timestampMillis = System.currentTimeMillis(),
        )
    }
}