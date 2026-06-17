package com.abbas.note.core.database.model

import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Relation
import androidx.room.ColumnInfo as CI

@Entity(tableName = "folder")
data class FolderEntity(
    @PrimaryKey(true)
    val id: Int,
    val name: String,
    @CI(name = "parent_folder_id")
    val parentFolderId: Int
)

data class FolderAndSubFolders(
    @Embedded val parent: FolderEntity,
    @Relation(
        entity = FolderEntity::class,
        parentColumn = "id",
        entityColumn = "parent_folder_id"
    )
    val children: List<FolderEntity>
)

