package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Voice
import javax.inject.Inject

class StoreVoicesUseCase @Inject constructor(
    private val repository: NoteRepository
) {
    suspend operator fun invoke(noteId: Long, voices: List<Voice>) {
        if (noteId > 0) {
            repository.storeVoices(noteId, voices)
        }
    }
}
