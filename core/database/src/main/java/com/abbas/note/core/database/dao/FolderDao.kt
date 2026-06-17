package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.abbas.note.core.database.model.FolderAndSubFolders
import com.abbas.note.core.database.model.FolderEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FolderDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNewFolder(vararg folder: FolderEntity): Int

    @Delete
    suspend fun deleteFolder(vararg folder: FolderEntity): Int

    @Update
    suspend fun updateFolder(vararg folder: FolderEntity): Int

    @Query("SELECT * FROM folder WHERE id = :id")
    suspend fun getFolderById(id: Int): FolderEntity?

    @Query("SELECT * FROM folder WHERE parent_folder_id = :parentFolderId")
    fun getChildFolders(parentFolderId: Int): Flow<List<FolderEntity>>

    @Transaction
    @Query("SELECT * FROM folder WHERE id = :folderId")
    fun getFolderWithChildren(folderId: Int): Flow<FolderAndSubFolders>

    @Transaction
    @Query("SELECT * FROM folder WHERE parent_folder_id IS NULL")
    fun getRootFoldersWithSubFolders(): Flow<List<FolderAndSubFolders>>

}