package com.mathdroid.app.di

import android.content.Context
import androidx.room.Room
import com.mathdroid.app.data.local.MathDroidDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    private const val DATABASE_NAME = "mathdroid_db"

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): MathDroidDatabase {
        return Room.databaseBuilder(
            context,
            MathDroidDatabase::class.java,
            DATABASE_NAME
        ).build()
    }

    @Provides
    fun provideCalculationDao(db: MathDroidDatabase) = db.calculationDao()

    @Provides
    fun provideNotebookDao(db: MathDroidDatabase) = db.notebookDao()
}
