package com.abbas.note.core.database.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.abbas.note.core.model.Folder
import com.abbas.note.core.model.ROOT_FOLDER_ID
import androidx.room.ColumnInfo as CI

@Entity(tableName = "folder")
data class FolderEntity(
    @PrimaryKey(true)
    val id: Long = 0,
    val name: String,
    @CI(name = "parent_folder_id")
    val parentFolderId: Long = ROOT_FOLDER_ID
)

fun FolderEntity.asExternalModel() = Folder(
    id = id,
    name = name,
    parentFolderId = parentFolderId
)

fun Folder.asEntityModel() = FolderEntity(
    id = id,
    name = name,
    parentFolderId = parentFolderId
)