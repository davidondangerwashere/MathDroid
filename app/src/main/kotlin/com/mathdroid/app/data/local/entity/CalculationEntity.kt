package com.mathdroid.app.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "calculations")
data class CalculationEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val expression: String,
    val result: String,
    val module: String,           // "calculator", "cas", "matrix", etc.
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false,
    val notebookId: Long? = null  // null = standalone, else belongs to notebook
)
