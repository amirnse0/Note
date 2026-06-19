package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.FolderRepository
import com.abbas.note.core.model.Folder
import javax.inject.Inject

class UpdateFolderUseCase @Inject constructor(
    private val folderRepository: FolderRepository
) {
    suspend operator fun invoke(folder: Folder) {
        folderRepository.updateFolder(folder)
    }
}