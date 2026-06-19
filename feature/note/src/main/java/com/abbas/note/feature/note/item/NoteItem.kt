package com.abbas.note.feature.note.item

import com.abbas.note.core.model.Note
import com.abbas.note.core.model.NoteStatus
import com.abbas.note.core.ui.DateTimeUiText
import com.abbas.note.feature.note.util.toSmartDateTime

data class NoteItem(
    val id: Int = 0,
    val title: String,
    val content: String,
    val createdAt: DateTimeUiText,
    val updatedAt: DateTimeUiText,
    val color: Int,
    val showContent: Boolean = true,
    val status: NoteStatus = NoteStatus.NORMAL,
    val folderId: Int = -1
)

fun Note.asUiModel() = NoteItem(
    id = id.toInt(),
    title = title,
    content = content,
    createdAt = createdAt.toSmartDateTime(),
    updatedAt = updatedAt.toSmartDateTime(),
    color = color,
    showContent = showContent,
    status = status,
    folderId = folderId.toInt()
)