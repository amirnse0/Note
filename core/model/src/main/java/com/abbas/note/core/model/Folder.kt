package com.abbas.note.core.model

data class Folder(
    val id: Int = 0,
    val name: String,
    val parentFolder: Folder? = null
)
