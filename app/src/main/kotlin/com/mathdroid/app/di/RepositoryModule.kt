package com.mathdroid.app.di

import com.mathdroid.app.data.repository.CalculationRepositoryImpl
import com.mathdroid.app.data.repository.NotebookRepositoryImpl
import com.mathdroid.app.domain.repository.CalculationRepository
import com.mathdroid.app.domain.repository.NotebookRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindCalculationRepository(
        impl: CalculationRepositoryImpl
    ): CalculationRepository

    @Binds
    @Singleton
    abstract fun bindNotebookRepository(
        impl: NotebookRepositoryImpl
    ): NotebookRepository
}
