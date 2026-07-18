package com.abbas.note.feature.note.item

import com.abbas.note.core.model.Note
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.core.ui.DateTimeUiText
import com.abbas.note.feature.note.util.toSmartDateTime

data class NoteItem(
    val id: Long = 0,
    val title: String,
    val subtitle: String = "",
    val content: String,
    val createdAt: DateTimeUiText,
    val updatedAt: DateTimeUiText,
    val color: Int,
    val showContent: Boolean = true,
    val isPinned: Boolean = false,
    val status: NoteStatus = NoteStatus.NORMAL,
    val folderId: Long = -1
)

fun Note.asUiModel() = NoteItem(
    id = id,
    title = title,
    subtitle = subtitle,
    content = content,
    createdAt = createdAt.toSmartDateTime(),
    updatedAt = updatedAt.toSmartDateTime(),
    color = color,
    showContent = showContent,
    isPinned = isPinned,
    status = status,
    folderId = folderId
)
