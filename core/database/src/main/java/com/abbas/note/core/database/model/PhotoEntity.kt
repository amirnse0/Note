package com.abbas.note.core.database.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.PrimaryKey
import com.abbas.note.core.model.Photo

@Entity(
    tableName = "photo",
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class PhotoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    @ColumnInfo(name = "note_id", index = true)
    val noteId: Long,
    val path: String,
    val subtitle: String = ""
)

fun PhotoEntity.asExternalModel() = Photo(
    id = id,
    noteId = noteId,
    path = path,
    subtitle = subtitle
)

fun Photo.asEntityModel() = PhotoEntity(
    id = id,
    noteId = noteId,
    path = path,
    subtitle = subtitle
)
