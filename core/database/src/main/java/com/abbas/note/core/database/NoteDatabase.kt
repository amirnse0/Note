package com.abbas.note.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.abbas.note.core.database.dao.FolderDao
import com.abbas.note.core.database.dao.LabelDao
import com.abbas.note.core.database.dao.NoteDao
import com.abbas.note.core.database.model.FolderEntity
import com.abbas.note.core.database.model.LabelEntity
import com.abbas.note.core.database.model.LabelFtsEntity
import com.abbas.note.core.database.model.NoteEntity
import com.abbas.note.core.database.model.NoteFtsEntity
import com.abbas.note.core.database.model.NoteLabelCrossRef

@Database(
    entities = [
        NoteEntity::class,
        FolderEntity::class,
        LabelEntity::class,
        NoteLabelCrossRef::class,
        NoteFtsEntity::class,
        LabelFtsEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class NoteDatabase : RoomDatabase() {

    abstract val noteDao: NoteDao
    abstract val folderDao: FolderDao
    abstract val labelDao: LabelDao

    companion object {
        @Volatile
        private var INSTANCE: NoteDatabase? = null

        fun getInstance(context: Context): NoteDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    NoteDatabase::class.java,
                    "notebook_db"
                )
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}