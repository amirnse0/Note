package com.abbas.note.core.database

import com.abbas.note.core.database.model.FolderEntity
import com.abbas.note.core.database.model.LabelEntity
import com.abbas.note.core.database.model.NoteEntity

val FAKE_LABEL = LabelEntity(name = "Label")

val FAKE_NOTE = NoteEntity(
    title = "My Note",
    content = "This note should be saved in the DB.",
    createdAt = System.currentTimeMillis(),
    updatedAt = System.currentTimeMillis(),
    color = 0xFFFFFF,
    status = "NORMAL",
    folderId = null
)

val FAKE_FOLDER = FolderEntity(name = "folder")
