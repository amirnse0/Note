package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.FolderRepository
import com.abbas.note.core.common.di.Dispatcher
import com.abbas.note.core.common.di.NoteDispatcher
import com.abbas.note.core.common.exception.StorageException
import com.abbas.note.core.common.result.Result
import com.abbas.note.core.model.Folder
import com.abbas.note.core.model.Note
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

class DeleteFolderUseCase @Inject constructor(
    private val folderRepository: FolderRepository,
    private val loadFolderNotes: LoadFolderNotesUseCase,
    private val deleteNote: DeleteNoteUseCase,
    @Dispatcher(NoteDispatcher.IO) private val dispatcher: CoroutineDispatcher
) {
    suspend operator fun invoke(folder: Folder) {
        withContext(dispatcher) {
            when(val notesResult = loadFolderNotes(folder.id.toInt()).first()) {
                is Result.Error -> throw StorageException.DatabaseWriteException()
                Result.Loading -> Unit
                is Result.Success<List<Note>> -> notesResult.data.forEach { note ->
                    deleteNote(note)
                }
            }

            folderRepository.deleteFolder(folder)
        }

    }
}