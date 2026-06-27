package com.abbas.note.core.model

data class Note(
    val id: Long = 0,
    val title: String,
    val content: String,
    val createdAt: Long,
    val updatedAt: Long,
    val color: Int,
    val showContent: Boolean = true,
    val isPinned: Boolean = false,
    val status: NoteStatus = NoteStatus.NORMAL,
    val folderId: Long = -1
)