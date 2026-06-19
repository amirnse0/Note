package com.abbas.note.feature.note.item

data class FolderItem(
    val id: Int = 0,
    val name: String,
    val parentFolderId: Int
)
