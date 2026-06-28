package com.abbas.note.core.database.di

import android.content.Context
import com.abbas.note.core.database.NoteDatabase
import com.abbas.note.core.database.dao.FolderDao
import com.abbas.note.core.database.dao.LabelDao
import com.abbas.note.core.database.dao.NoteDao
import com.abbas.note.core.database.dao.PhotoDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {
    @Provides
    @Singleton
    fun providesNoteDatabase(
        @ApplicationContext context: Context
    ): NoteDatabase = NoteDatabase.getInstance(context)

    @Provides
    fun providesNoteDao(noteDatabase: NoteDatabase): NoteDao = noteDatabase.noteDao

    @Provides
    fun providesFolderDao(noteDatabase: NoteDatabase): FolderDao = noteDatabase.folderDao

    @Provides
    fun providesLabelDao(noteDatabase: NoteDatabase): LabelDao = noteDatabase.labelDao

    @Provides
    fun providesPhotoDao(noteDatabase: NoteDatabase): PhotoDao = noteDatabase.photoDao

    @Provides
    fun providesVoiceDao(noteDatabase: NoteDatabase): com.abbas.note.core.database.dao.VoiceDao = noteDatabase.voiceDao
}