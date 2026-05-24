package com.mathdroid.app.data.local.dao

import androidx.room.*
import com.mathdroid.app.data.local.entity.NotebookBlockEntity
import com.mathdroid.app.data.local.entity.NotebookEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NotebookDao {
    @Query("SELECT * FROM notebooks ORDER BY updatedAt DESC")
    fun getAllNotebooks(): Flow<List<NotebookEntity>>

    @Query("SELECT * FROM notebooks WHERE id = :id")
    suspend fun getNotebookById(id: Long): NotebookEntity?

    @Query("SELECT * FROM notebook_blocks WHERE notebookId = :notebookId ORDER BY position ASC")
    fun getBlocksForNotebook(notebookId: Long): Flow<List<NotebookBlockEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotebook(notebook: NotebookEntity): Long

    @Update
    suspend fun updateNotebook(notebook: NotebookEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlock(block: NotebookBlockEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBlocks(blocks: List<NotebookBlockEntity>)

    @Update
    suspend fun updateBlock(block: NotebookBlockEntity)

    @Delete
    suspend fun deleteBlock(block: NotebookBlockEntity)

    @Delete
    suspend fun deleteNotebook(notebook: NotebookEntity)

    @Query("UPDATE notebook_blocks SET position = :position WHERE id = :id")
    suspend fun updateBlockPosition(id: Long, position: Int)

    @Query("UPDATE notebooks SET updatedAt = :timestamp WHERE id = :id")
    suspend fun touchNotebook(id: Long, timestamp: Long = System.currentTimeMillis())
}
