package com.abbas.note.core.model

data class Folder(
    val id: Long = 0,
    val name: String,
    val parentFolderId: Long = ROOT_FOLDER_ID
)
