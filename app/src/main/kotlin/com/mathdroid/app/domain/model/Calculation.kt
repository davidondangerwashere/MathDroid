package com.mathdroid.app.domain.model

data class Calculation(
    val id: Long = 0,
    val expression: String,
    val result: String,
    val module: String,
    val timestamp: Long = System.currentTimeMillis(),
    val isFavorite: Boolean = false
)
