package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.model.WaterEntry
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

/** Every logged drink, newest first. */
class ObserveIntakeHistoryUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    operator fun invoke(): Flow<List<WaterEntry>> = waterRepository.observeAllEntries()
}
