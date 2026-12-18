package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import com.klaudjoshkurta.hydro.utils.todayRangeMillis
import javax.inject.Inject

class ResetTodayIntakeUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
) {
    suspend operator fun invoke() {
        val (startMillis, endMillis) = todayRangeMillis()
        waterRepository.deleteEntriesBetween(startMillis, endMillis)
    }
}