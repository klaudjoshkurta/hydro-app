package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import javax.inject.Inject

class DeleteWaterEntryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke(entryId: Long) {
        waterRepository.deleteEntry(entryId)
    }
}