package com.klaudjoshkurta.hydro.domain.usecases

import com.klaudjoshkurta.hydro.domain.repository.DayBoundaryRepository
import com.klaudjoshkurta.hydro.domain.repository.WaterRepository
import javax.inject.Inject

class ResetTodayIntakeUseCase @Inject constructor(
    private val waterRepository: WaterRepository,
    private val dayBoundaryRepository: DayBoundaryRepository,
) {
    suspend operator fun invoke() {
        val today = dayBoundaryRepository.today()
        waterRepository.deleteEntriesBetween(today.startMillis, today.endMillis)
    }
}
