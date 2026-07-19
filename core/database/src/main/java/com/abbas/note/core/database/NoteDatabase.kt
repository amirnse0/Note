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
import com.abbas.note.core.database.model.PhotoEntity
import com.abbas.note.core.database.dao.PhotoDao
import com.abbas.note.core.database.model.VoiceEntity
import com.abbas.note.core.database.dao.VoiceDao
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

val MIGRATION_4_5 = object : Migration(4, 5) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `photo` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `note_id` INTEGER NOT NULL,
                `path` TEXT NOT NULL,
                FOREIGN KEY(`note_id`) REFERENCES `note`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_photo_note_id` ON `photo` (`note_id`)")
    }
}

val MIGRATION_5_6 = object : Migration(5, 6) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS `voice` (
                `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                `note_id` INTEGER NOT NULL,
                `path` TEXT NOT NULL,
                FOREIGN KEY(`note_id`) REFERENCES `note`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
            )
        """)
        db.execSQL("CREATE INDEX IF NOT EXISTS `index_voice_note_id` ON `voice` (`note_id`)")
    }
}

val MIGRATION_6_7 = object : Migration(6, 7) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `voice` ADD COLUMN `name` TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_7_8 = object : Migration(7, 8) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL("ALTER TABLE `note` ADD COLUMN `subtitle` TEXT NOT NULL DEFAULT ''")
        db.execSQL("ALTER TABLE `voice` ADD COLUMN `caption` TEXT NOT NULL DEFAULT ''")
    }
}

val MIGRATION_8_9 = object : Migration(8, 9) {
    override fun migrate(db: SupportSQLiteDatabase) {
        // Each picture carries its own subtitle, so it is removed with the picture row.
        db.execSQL("ALTER TABLE `photo` ADD COLUMN `subtitle` TEXT NOT NULL DEFAULT ''")
    }
}

@Database(
    entities = [
        NoteEntity::class,
        FolderEntity::class,
        LabelEntity::class,
        NoteLabelCrossRef::class,
        NoteFtsEntity::class,
        LabelFtsEntity::class,
        PhotoEntity::class,
        VoiceEntity::class
    ],
    version = 9,
    exportSchema = true
)
@TypeConverters(ChecklistConverter::class)
abstract class NoteDatabase : RoomDatabase() {

    abstract val noteDao: NoteDao
    abstract val folderDao: FolderDao
    abstract val labelDao: LabelDao
    abstract val photoDao: PhotoDao
    abstract val voiceDao: VoiceDao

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
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6, MIGRATION_6_7, MIGRATION_7_8, MIGRATION_8_9)
                    .build()

                INSTANCE = instance
                instance
            }
        }
    }
}