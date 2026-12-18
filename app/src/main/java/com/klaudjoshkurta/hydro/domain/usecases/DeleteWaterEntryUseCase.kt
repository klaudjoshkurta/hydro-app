package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import javax.inject.Inject

class DeleteWaterEntryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke(entryId: Long) {
        waterRepository.deleteEntry(entryId)
    }
}