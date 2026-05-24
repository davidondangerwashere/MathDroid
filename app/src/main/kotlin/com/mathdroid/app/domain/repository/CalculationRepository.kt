package com.mathdroid.app.domain.repository

import com.mathdroid.app.domain.model.Calculation
import kotlinx.coroutines.flow.Flow

interface CalculationRepository {
    fun getRecentCalculations(): Flow<List<Calculation>>
    fun getCalculationsByModule(module: String): Flow<List<Calculation>>
    fun getFavorites(): Flow<List<Calculation>>
    fun searchCalculations(query: String): Flow<List<Calculation>>
    suspend fun insertCalculation(calculation: Calculation)
    suspend fun toggleFavorite(id: Long)
    suspend fun deleteCalculation(calculation: Calculation)
    suspend fun clearModuleHistory(module: String)
}
