package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.NoteRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllNoteLabelCrossRefsUseCase @Inject constructor(
    private val noteRepository: NoteRepository
) {
    operator fun invoke(): Flow<List<Pair<Long, Long>>> {
        return noteRepository.getAllNoteLabelCrossRefs()
    }
}
