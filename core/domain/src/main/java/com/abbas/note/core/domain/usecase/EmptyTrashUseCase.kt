package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import javax.inject.Inject

class EmptyTrashUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke() {
        noteRepository.emptyTrash()
    }
}
