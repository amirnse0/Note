package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.LabelRepository
import com.abbas.note.core.model.Label
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetAllLabelsUseCase @Inject constructor(
    private val labelRepository: LabelRepository
) {
    operator fun invoke(): Flow<List<Label>> {
        return labelRepository.getAllLabels()
    }
}
