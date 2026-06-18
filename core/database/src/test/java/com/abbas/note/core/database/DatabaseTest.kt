package com.abbas.note.core.database

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.abbas.note.core.database.dao.FolderDao
import com.abbas.note.core.database.dao.LabelDao
import com.abbas.note.core.database.dao.NoteDao
import org.junit.After
import org.junit.Before
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner

@RunWith(RobolectricTestRunner::class)
abstract class DatabaseTest {

    private lateinit var database: NoteDatabase
    protected lateinit var noteDao: NoteDao
    protected lateinit var folderDao: FolderDao
    protected lateinit var labelDao: LabelDao

    @Before
    fun setup() {
        database = run {
            val context = ApplicationProvider.getApplicationContext<Context>()
            Room.inMemoryDatabaseBuilder(
                context,
                NoteDatabase::class.java,
            )
                .allowMainThreadQueries()
                .build()
        }
        noteDao = database.noteDao
        folderDao = database.folderDao
        labelDao = database.labelDao
    }

    @After
    fun teardown() = database.close()
}