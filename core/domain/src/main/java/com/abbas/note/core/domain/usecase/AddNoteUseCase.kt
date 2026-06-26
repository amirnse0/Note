package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.common.exception.ValidationException
import com.abbas.note.core.model.Note
import javax.inject.Inject

class AddNoteUseCase @Inject constructor(
    private val noteRepository: NoteRepository
){
    suspend operator fun invoke(note: Note, labelIds: List<Int> = emptyList()) {
        if (note.title.isBlank() && note.content.isBlank()) throw ValidationException.EmptyContentTitleException()
        if (labelIds.isEmpty()) {
            noteRepository.insertNote(note)
        } else {
            noteRepository.insertNoteWithLabels(note, labelIds)
        }
    }
}