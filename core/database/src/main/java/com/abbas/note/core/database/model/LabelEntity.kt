package com.abbas.note.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.abbas.note.core.model.Label

@Entity(tableName = "label")
data class LabelEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String
)

fun LabelEntity.asExternalModel() = Label(
    id = id,
    name = name
)

fun Label.asEntityModel() = LabelEntity(
    id = id,
    name = name
)