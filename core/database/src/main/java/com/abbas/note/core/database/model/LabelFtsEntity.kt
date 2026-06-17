package com.abbas.note.core.database.model

import androidx.room.ColumnInfo as CI
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Fts4
@Entity(tableName = "label_fts")
class LabelFtsEntity(
    @PrimaryKey
    @CI(name = "rowid")
    val id: Int,
    val name: String
)