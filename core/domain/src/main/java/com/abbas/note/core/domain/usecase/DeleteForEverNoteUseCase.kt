package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Note
import javax.inject.Inject

class DeleteForEverNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(note: Note) {
        noteRepository.deleteNote(note)
    }
}