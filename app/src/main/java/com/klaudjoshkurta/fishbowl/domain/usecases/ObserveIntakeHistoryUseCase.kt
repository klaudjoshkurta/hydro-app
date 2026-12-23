package com.klaudjoshkurta.fishbowl.domain.usecases

import com.klaudjoshkurta.fishbowl.domain.model.WaterEntry
import com.klaudjoshkurta.fishbowl.domain.repository.WaterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Every logged drink, newest first. */
class ObserveIntakeHistoryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    operator fun invoke(): Flow<List<WaterEntry>> = waterRepository.observeAllEntries()
}
