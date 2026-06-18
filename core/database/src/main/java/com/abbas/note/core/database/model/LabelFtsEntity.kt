package com.abbas.note.core.database.model

import androidx.room.ColumnInfo as CI
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Fts4(contentEntity = LabelEntity::class)
@Entity(tableName = "label_fts")
internal class LabelFtsEntity(
    @PrimaryKey
    @CI(name = "rowid")
    val id: Long,
    val name: String
)