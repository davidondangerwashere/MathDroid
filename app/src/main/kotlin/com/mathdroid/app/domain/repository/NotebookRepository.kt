package com.mathdroid.app.domain.repository

import com.mathdroid.app.domain.model.Notebook
import com.mathdroid.app.domain.model.NotebookBlock
import kotlinx.coroutines.flow.Flow

interface NotebookRepository {
    fun getAllNotebooks(): Flow<List<Notebook>>
    fun getBlocksForNotebook(notebookId: Long): Flow<List<NotebookBlock>>
    suspend fun insertNotebook(notebook: Notebook): Long
    suspend fun insertBlock(block: NotebookBlock)
    suspend fun deleteNotebook(notebook: Notebook)
}
