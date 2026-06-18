package com.abbas.note.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.ColumnInfo as CI

const val ROOT_FOLDER_ID = -1L
@Entity(tableName = "folder")
data class FolderEntity(
    @PrimaryKey(true)
    val id: Long = 0,
    val name: String,
    @CI(name = "parent_folder_id")
    val parentFolderId: Long = ROOT_FOLDER_ID
)