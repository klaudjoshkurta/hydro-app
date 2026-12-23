package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.model.DrinkContainer
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import javax.inject.Inject

class AddWaterEntryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke(
        amountMl: Int,
        container: DrinkContainer? = null,
        timestampMillis: Long = System.currentTimeMillis(),
        customContainerId: String? = null,
    ) {
        require(amountMl > 0) { "Water amount must be positive." }
        require(container == null || customContainerId == null)
        waterRepository.addEntry(
            amountMl = amountMl,
            timestampMillis = timestampMillis,
            container = container,
            customContainerId = customContainerId,
        )
    }
}
