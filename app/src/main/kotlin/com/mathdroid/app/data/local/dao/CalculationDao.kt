package com.mathdroid.app.data.local.dao

import androidx.room.*
import com.mathdroid.app.data.local.entity.CalculationEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CalculationDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalculation(calculation: CalculationEntity)

    @Query("SELECT * FROM calculations ORDER BY timestamp DESC")
    fun getRecentCalculations(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE module = :module ORDER BY timestamp DESC")
    fun getCalculationsByModule(module: String): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE isFavorite = 1 ORDER BY timestamp DESC")
    fun getFavorites(): Flow<List<CalculationEntity>>

    @Query("SELECT * FROM calculations WHERE expression LIKE '%' || :query || '%'")
    fun searchCalculations(query: String): Flow<List<CalculationEntity>>

    @Query("UPDATE calculations SET isFavorite = NOT isFavorite WHERE id = :id")
    suspend fun toggleFavorite(id: Long)

    @Delete
    suspend fun deleteCalculation(calculation: CalculationEntity)

    @Query("DELETE FROM calculations WHERE module = :module")
    suspend fun clearModuleHistory(module: String)
}
