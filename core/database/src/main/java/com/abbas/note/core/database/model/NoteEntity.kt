package com.abbas.note.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo as CI

@Entity(tableName = "note")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val content: String,
    @CI(name = "created_at")
    val createdAt: Long,
    @CI(name = "updated_at")
    val updatedAt: Long,
    val color: Int,
    @CI(name = "show_content")
    val showContent: Boolean = true,
    val status: String,
    @CI(name = "folder_id")
    val folderId: Long? = null,
)