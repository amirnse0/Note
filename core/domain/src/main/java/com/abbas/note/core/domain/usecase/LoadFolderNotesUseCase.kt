package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.common.exception.StorageException
import com.abbas.note.core.common.exception.ValidationException
import com.abbas.note.core.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import com.abbas.note.core.common.result.Result
import com.abbas.note.core.common.result.asResult
import kotlinx.coroutines.flow.catch

class LoadFolderNotesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    operator fun invoke(folderId: Int): Flow<Result<List<Note>>> {
        if (folderId < -1L) {
            return flow {
                emit(Result.Error(ValidationException.ItemNotFoundException("Folder", folderId)))
            }
        }

        return repository.getNotesInFolder(folderId).asResult()
    }
}