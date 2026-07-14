package com.abbas.core.data.di

import com.abbas.core.data.reopsitory.DefaultFolderRepository
import com.abbas.core.data.reopsitory.DefaultLabelRepository
import com.abbas.core.data.reopsitory.DefaultNoteRepository
import com.abbas.core.data.reopsitory.DefaultProRepository
import com.abbas.core.data.reopsitory.DefaultSettingsRepository
import com.abbas.core.data.reopsitory.FolderRepository
import com.abbas.core.data.reopsitory.LabelRepository
import com.abbas.core.data.reopsitory.NoteRepository
import com.abbas.core.data.reopsitory.ProRepository
import com.abbas.core.data.reopsitory.SettingsRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class DataModule {
    @Binds
    abstract fun bindsNoteRepository(noteRepository: DefaultNoteRepository): NoteRepository

    @Binds
    abstract fun bindsFolderRepository(folderRepository: DefaultFolderRepository): FolderRepository

    @Binds
    abstract fun bindsLabelRepository(labelRepository: DefaultLabelRepository): LabelRepository

    @Binds
    abstract fun bindsSettingsRepository(settingsRepository: DefaultSettingsRepository): SettingsRepository

    @Binds
    abstract fun bindsProRepository(proRepository: DefaultProRepository): ProRepository
}