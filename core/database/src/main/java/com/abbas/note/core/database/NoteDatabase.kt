package com.abbas.note.core.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.abbas.note.core.database.dao.FolderDao
import com.abbas.note.core.database.dao.LabelDao
import com.abbas.note.core.database.dao.NoteDao
import com.abbas.note.core.database.model.FolderEntity
import com.abbas.note.core.database.model.LabelEntity
import com.abbas.note.core.database.model.LabelFtsEntity
import com.abbas.note.core.database.model.NoteEntity
import com.abbas.note.core.database.model.NoteFtsEntity
import com.abbas.note.core.database.model.NoteLabelCrossRef
import com.abbas.note.core.database.util.ChecklistConverter

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE note ADD COLUMN is_pinned INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_2_3 = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE note ADD COLUMN has_checkboxes INTEGER NOT NULL DEFAULT 0")
    }
}

val MIGRATION_3_4 = object : Migration(3, 4) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE note ADD COLUMN checklist TEXT NOT NULL DEFAULT '[]'")
    }
}

@Database(
    entities = [
        NoteEntity::class,
        FolderEntity::class,
        LabelEntity::class,
        NoteLabelCrossRef::class,
        NoteFtsEntity::class,
        LabelFtsEntity::class
    ],
    version = 4,
    exportSchema = true
)
@TypeConverters(ChecklistConverter::class)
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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}