package com.mathdroid.app.domain.usecase.calculator

import com.mathdroid.app.domain.model.Calculation
import com.mathdroid.app.domain.repository.CalculationRepository
import javax.inject.Inject

class SaveCalculationUseCase @Inject constructor(private val repository: CalculationRepository) {
    suspend operator fun invoke(calculation: Calculation) {
        repository.insertCalculation(calculation)
    }
}
