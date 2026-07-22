package com.abbas.core.data.reopsitory

import com.abbas.note.core.database.dao.FolderDao
import com.abbas.note.core.database.model.asEntityModel
import com.abbas.note.core.database.model.asExternalModel
import com.abbas.note.core.model.Folder
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultFolderRepository @Inject constructor(
    private val folderDao: FolderDao
): FolderRepository {
    override fun getChildFolders(parentFolderId: Int): Flow<List<Folder>> {
        return folderDao.getChildFolders(parentFolderId.toLong()).map { folderEntities ->
            folderEntities.map { it.asExternalModel() }
        }
    }

    override fun getAllFolders(): Flow<List<Folder>> {
        return folderDao.getAllFolders().map { folderEntities ->
            folderEntities.map { it.asExternalModel() }
        }
    }

    override suspend fun getFolderById(id: Int): Folder? {
        return folderDao.getFolderById(id.toLong())?.asExternalModel()
    }

    override suspend fun insertFolder(folder: Folder): Long {
        return folderDao.insertNewFolder(folder.asEntityModel())
    }

    override suspend fun updateFolder(folder: Folder) {
        folderDao.updateFolder(folder.asEntityModel())
    }

    override suspend fun deleteFolder(folder: Folder) {
        folderDao.deleteFolder(folder.asEntityModel())
    }

}