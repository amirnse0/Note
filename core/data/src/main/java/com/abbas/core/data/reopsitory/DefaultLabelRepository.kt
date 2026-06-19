package com.abbas.core.data.reopsitory

import com.abbas.note.core.database.dao.LabelDao
import com.abbas.note.core.database.model.asEntityModel
import com.abbas.note.core.database.model.asExternalModel
import com.abbas.note.core.model.Label
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultLabelRepository @Inject constructor(
    private val labelDao: LabelDao
): LabelRepository {
    override suspend fun getLabelById(id: Int): Label? {
        return labelDao.getLabelById(id.toLong())?.asExternalModel()
    }

    override suspend fun insertLabel(label: Label): Long {
        return labelDao.insertLabel(label.asEntityModel())
    }

    override suspend fun deleteLabel(label: Label) {
        labelDao.deleteLabel(label.asEntityModel())
    }

    override suspend fun updateLabel(label: Label) {
        labelDao.updateLabel(label.asEntityModel())
    }

    override fun searchLabels(query: String): Flow<List<Label>> {
        return labelDao.searchLabels(query).map { labelEntities ->
            labelEntities.map { it.asExternalModel() }
        }
    }

    override fun getAllLabels(): Flow<List<Label>> {
        return labelDao.getAllLabels().map { labelEntities ->
            labelEntities.map { it.asExternalModel() }
        }
    }
}