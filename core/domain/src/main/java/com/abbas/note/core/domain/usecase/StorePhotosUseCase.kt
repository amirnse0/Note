package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.note.core.model.Photo
import javax.inject.Inject

class StorePhotosUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    suspend operator fun invoke(noteId: Long, photos: List<Photo>) {
        noteRepository.storePhotos(noteId, photos)
    }
}
