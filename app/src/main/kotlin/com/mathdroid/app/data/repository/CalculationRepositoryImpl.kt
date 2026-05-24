package com.mathdroid.app.data.repository

import com.mathdroid.app.data.local.dao.CalculationDao
import com.mathdroid.app.data.local.entity.CalculationEntity
import com.mathdroid.app.domain.model.Calculation
import com.mathdroid.app.domain.repository.CalculationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class CalculationRepositoryImpl @Inject constructor(private val dao: CalculationDao) : CalculationRepository {
    override fun getRecentCalculations(): Flow<List<Calculation>> = dao.getRecentCalculations().map { it.map { e -> e.toDomain() } }
    override fun getCalculationsByModule(module: String): Flow<List<Calculation>> = dao.getCalculationsByModule(module).map { it.map { e -> e.toDomain() } }
    override fun getFavorites(): Flow<List<Calculation>> = dao.getFavorites().map { it.map { e -> e.toDomain() } }
    override fun searchCalculations(query: String): Flow<List<Calculation>> = dao.searchCalculations(query).map { it.map { e -> e.toDomain() } }
    override suspend fun insertCalculation(c: Calculation) = dao.insertCalculation(c.toEntity())
    override suspend fun toggleFavorite(id: Long) = dao.toggleFavorite(id)
    override suspend fun deleteCalculation(c: Calculation) = dao.deleteCalculation(c.toEntity())
    override suspend fun clearModuleHistory(m: String) = dao.clearModuleHistory(m)
}

fun CalculationEntity.toDomain() = Calculation(id, expression, result, module, timestamp, isFavorite)
fun Calculation.toEntity() = CalculationEntity(id, expression, result, module, timestamp, isFavorite)
