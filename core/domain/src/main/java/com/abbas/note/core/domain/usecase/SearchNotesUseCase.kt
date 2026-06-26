package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Note
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SearchNotesUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    operator fun invoke(query: String): Flow<List<Note>> {
        // Room FTS4 MATCH needs a trailing '*' for prefix matching
        val ftsQuery = if (query.isBlank()) "" else "$query*"
        return noteRepository.searchNotes(ftsQuery)
    }
}
