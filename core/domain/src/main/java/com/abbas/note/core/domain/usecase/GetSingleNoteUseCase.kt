package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.common.exception.ValidationException
import com.abbas.note.core.model.Note
import javax.inject.Inject

class GetSingleNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(id: Int): Note {
        return noteRepository.getNoteById(id) ?: throw ValidationException.ItemNotFoundException("Note", id)
    }
}