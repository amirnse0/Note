package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.NoteStatus
import javax.inject.Inject

class UnarchiveNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(note: Note) {
        noteRepository.updateNote(note.copy(status = NoteStatus.NORMAL))
    }
}