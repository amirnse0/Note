package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.abbas.note.core.database.model.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewFolder(folder: FolderEntity): Long

    @Update
    suspend fun updateFolder(folder: FolderEntity): Int

    @Query("SELECT * FROM folder WHERE id = :id")
    suspend fun getFolderById(id: Long): FolderEntity?

    @Query("SELECT * FROM folder WHERE parent_folder_id = :parentFolderId")
    fun getChildFolders(parentFolderId: Long): Flow<List<FolderEntity>>

    @Query("SELECT * FROM folder ORDER BY name COLLATE NOCASE ASC")
    fun getAllFolders(): Flow<List<FolderEntity>>

    @Delete
    suspend fun deleteRawFolder(folder: FolderEntity): Int

    @Query("UPDATE note SET folder_id = -1 WHERE folder_id = :folderId")
    suspend fun moveNotesToRoot(folderId: Long)

    @Query("SELECT * FROM folder WHERE parent_folder_id = :parentFolderId")
    suspend fun getChildFoldersSync(parentFolderId: Long): List<FolderEntity>

    @Transaction
    suspend fun deleteFolder(folder: FolderEntity) {
        moveNotesToRoot(folder.id)
        val children = getChildFoldersSync(folder.id)
        children.forEach { childFolder ->
            deleteFolder(childFolder)
        }

        deleteRawFolder(folder)
    }
}