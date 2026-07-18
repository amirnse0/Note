package com.abbas.note.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.abbas.note.core.model.Voice

@Entity(
    tableName = "voice",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class VoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "note_id", index = true) val noteId: Long,
    val path: String,
    val name: String = "",
    val caption: String = ""
)

fun VoiceEntity.asExternalModel() = Voice(
    id = id,
    noteId = noteId,
    path = path,
    name = name,
    caption = caption
)

fun Voice.asEntityModel() = VoiceEntity(
    id = id,
    noteId = noteId,
    path = path,
    name = name,
    caption = caption
)
