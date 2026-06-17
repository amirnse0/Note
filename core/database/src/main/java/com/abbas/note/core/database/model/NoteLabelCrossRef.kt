package com.abbas.note.core.database.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.Junction
import androidx.room.Relation
import androidx.room.ColumnInfo as CI

@Entity(primaryKeys = ["note_id", "label_id"], tableName = "note_label_cross_ref")
data class NoteLabelCrossRef(
    @CI(name = "note_id")
    val noteId: Int,
    @CI(name = "label_id")
    val labelId: Int
)

data class NotesAndLabels(
    @Embedded val note: NoteEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteLabelCrossRef::class,
            parentColumn = "note_id",
            entityColumn = "label_id"
        )
    )
    val labels: List<LabelEntity>
)

data class LabelsAndNotes(
    @Embedded val label: LabelEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "id",
        associateBy = Junction(
            value = NoteLabelCrossRef::class,
            parentColumn = "label_id",
            entityColumn = "note_id"
        )
    )
    val notes: List<NoteEntity>
)