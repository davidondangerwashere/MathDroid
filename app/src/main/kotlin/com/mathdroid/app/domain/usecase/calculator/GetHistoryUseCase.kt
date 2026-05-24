package com.mathdroid.app.domain.usecase.calculator

import com.mathdroid.app.domain.repository.CalculationRepository
import javax.inject.Inject

class GetHistoryUseCase @Inject constructor(private val repo: CalculationRepository) {
    fun getHistory(module: String) = repo.getCalculationsByModule(module)
    fun getRecent() = repo.getRecentCalculations()
}
