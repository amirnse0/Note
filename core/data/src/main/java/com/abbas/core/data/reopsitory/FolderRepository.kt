package com.abbas.core.data.reopsitory

import com.abbas.note.core.model.Folder
import kotlinx.coroutines.flow.Flow

interface FolderRepository {
    fun getChildFolders(parentFolderId: Int): Flow<List<Folder>>

    fun getAllFolders(): Flow<List<Folder>>

    suspend fun getFolderById(id: Int): Folder?
    suspend fun insertFolder(folder: Folder): Long
    suspend fun updateFolder(folder: Folder)
    suspend fun deleteFolder(folder: Folder)
}