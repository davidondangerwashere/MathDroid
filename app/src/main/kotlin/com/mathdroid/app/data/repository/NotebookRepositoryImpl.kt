package com.mathdroid.app.data.repository

import com.mathdroid.app.data.local.dao.NotebookDao
import com.mathdroid.app.data.local.entity.*
import com.mathdroid.app.domain.model.*
import com.mathdroid.app.domain.repository.NotebookRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class NotebookRepositoryImpl @Inject constructor(private val dao: NotebookDao) : NotebookRepository {
    override fun getAllNotebooks(): Flow<List<Notebook>> = dao.getAllNotebooks().map { list -> list.map { it.toDomain() } }
    override fun getBlocksForNotebook(notebookId: Long): Flow<List<NotebookBlock>> = dao.getBlocksForNotebook(notebookId).map { list -> list.map { it.toDomain() } }
    
    override suspend fun insertNotebook(n: Notebook): Long = dao.insertNotebook(n.toEntity())
    
    // এখানে আমরা Unit নিশ্চিত করছি
    override suspend fun insertBlock(b: NotebookBlock) {
        dao.insertBlock(b.toEntity())
    }
    
    override suspend fun deleteNotebook(n: Notebook) = dao.deleteNotebook(n.toEntity())
}

// ম্যাপিং ফাংশন
fun NotebookEntity.toDomain() = Notebook(id, title, description, createdAt, updatedAt, tags)
fun Notebook.toEntity() = NotebookEntity(id, title, description, createdAt, updatedAt, tags)
fun NotebookBlockEntity.toDomain() = NotebookBlock(id, notebookId, BlockType.valueOf(blockType), content, result, position)
fun NotebookBlock.toEntity() = NotebookBlockEntity(id, notebookId, blockType.name, content, result, position)
