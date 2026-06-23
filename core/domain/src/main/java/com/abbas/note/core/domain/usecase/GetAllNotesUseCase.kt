package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.NoteStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class GetAllNotesUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    operator fun invoke(): Flow<List<Note>> {
        return noteRepository.getAllNotes().map { notes ->
            // Only return NORMAL notes for the main screen, excluding TRASH and ARCHIVE
            notes.filter { it.status == NoteStatus.NORMAL }
        }
    }
}
