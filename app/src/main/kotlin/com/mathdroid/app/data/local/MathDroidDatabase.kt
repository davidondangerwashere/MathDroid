package com.mathdroid.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.mathdroid.app.data.local.entity.*
import com.mathdroid.app.data.local.dao.CalculationDao
import com.mathdroid.app.data.local.dao.NotebookDao

@Database(
    entities = [CalculationEntity::class, NotebookEntity::class, NotebookBlockEntity::class],
    version = 1,
    exportSchema = false
)
abstract class MathDroidDatabase : RoomDatabase() {
    abstract fun calculationDao(): CalculationDao
    abstract fun notebookDao(): NotebookDao
}
