package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.model.DrinkContainer
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import javax.inject.Inject

class AddWaterEntryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke(
        amountMl: Int,
        container: DrinkContainer? = null,
        timestampMillis: Long = System.currentTimeMillis(),
    ) {
        require(amountMl > 0) { "Water amount must be positive." }
        waterRepository.addEntry(
            amountMl = amountMl,
            timestampMillis = timestampMillis,
            container = container,
        )
    }
}
