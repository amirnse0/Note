package com.abbas.note.core.database.model

import androidx.room.ColumnInfo as CI
import androidx.room.Entity
import androidx.room.Fts4
import androidx.room.PrimaryKey

@Fts4(contentEntity = NoteEntity::class)
@Entity(tableName = "note_fts")
internal data class NoteFtsEntity(
    @PrimaryKey
    @CI(name = "rowid")
    val id: Long,
    val title: String,
    val content: String
)