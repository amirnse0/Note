package com.abbas.note.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.abbas.note.core.model.ChecklistItem
import com.abbas.note.core.model.Note
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.core.model.ROOT_FOLDER_ID
import androidx.room.ColumnInfo as CI

@Entity(tableName = "note")
data class NoteEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val subtitle: String = "",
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
    val folderId: Long = ROOT_FOLDER_ID,
    @CI(name = "is_pinned")
    val isPinned: Boolean = false,
    @CI(name = "has_checkboxes")
    val hasCheckboxes: Boolean = false,
    @CI(name = "checklist")
    val checklist: List<ChecklistItem> = emptyList()
)

fun NoteEntity.asExternalModel() = Note(
    id = id,
    title = title,
    subtitle = subtitle,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    color = color,
    showContent = showContent,
    isPinned = isPinned,
    hasCheckboxes = hasCheckboxes,
    checklist = checklist,
    photos = emptyList(), // Photos are populated via NoteWithPhotos
    status = NoteStatus.valueOf(status),
    folderId = folderId
)

fun Note.asEntityModel() = NoteEntity(
    id = id,
    title = title,
    subtitle = subtitle,
    content = content,
    createdAt = createdAt,
    updatedAt = updatedAt,
    color = color,
    showContent = showContent,
    isPinned = isPinned,
    hasCheckboxes = hasCheckboxes,
    checklist = checklist,
    status = status.toString(),
    folderId = folderId
)