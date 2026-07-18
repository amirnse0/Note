package com.abbas.note.core.model

data class Voice(
    val id: Long = 0,
    val noteId: Long = 0,
    val path: String,
    val name: String = "",
    val caption: String = ""
)
