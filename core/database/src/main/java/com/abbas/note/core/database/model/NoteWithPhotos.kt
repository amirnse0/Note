package com.abbas.note.core.database.model

import androidx.room.Embedded
import androidx.room.Relation
import com.abbas.note.core.model.Note

data class NoteWithPhotos(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "note_id"
    )
    val photos: List<PhotoEntity>,
    @Relation(
        parentColumn = "id",
        entityColumn = "note_id"
    )
    val voices: List<VoiceEntity>
)

fun NoteWithPhotos.asExternalModel(): Note {
    return note.asExternalModel().copy(
        photos = photos.map { it.asExternalModel() },
        voices = voices.map { it.asExternalModel() }
    )
}
