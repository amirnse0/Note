package com.abbas.note.core.database.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Junction
import androidx.room.Relation
import androidx.room.ColumnInfo as CI

@Entity(
    tableName = "note_label_cross_ref",
    primaryKeys = ["note_id", "label_id"],
    foreignKeys = [
        ForeignKey(
            entity = NoteEntity::class,
            parentColumns = ["id"],
            childColumns = ["note_id"],
            onDelete = ForeignKey.CASCADE
        ),
        ForeignKey(
            entity = LabelEntity::class,
            parentColumns = ["id"],
            childColumns = ["label_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        Index(value = ["label_id"]),
        Index(value = ["note_id"])
    ]
)
data class NoteLabelCrossRef(
    @CI(name = "note_id")
    val noteId: Long,
    @CI(name = "label_id")
    val labelId: Long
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