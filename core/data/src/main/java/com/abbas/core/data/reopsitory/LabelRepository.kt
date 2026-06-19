package com.abbas.core.data.reopsitory

import com.abbas.note.core.model.Label
import kotlinx.coroutines.flow.Flow

interface LabelRepository {
    suspend fun getLabelById(id: Int): Label?
    suspend fun insertLabel(label: Label): Long
    suspend fun deleteLabel(label: Label)
    suspend fun updateLabel(label: Label)

    fun searchLabels(query: String): Flow<List<Label>>
    fun getAllLabels(): Flow<List<Label>>
}