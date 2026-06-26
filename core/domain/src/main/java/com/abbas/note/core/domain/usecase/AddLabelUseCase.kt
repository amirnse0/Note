package com.abbas.note.core.domain.usecase

import com.abbas.core.data.reopsitory.LabelRepository
import com.abbas.note.core.model.Label
import javax.inject.Inject

class AddLabelUseCase @Inject constructor(
    private val labelRepository: LabelRepository
) {
    suspend operator fun invoke(label: Label): Long {
        return labelRepository.insertLabel(label)
    }
}