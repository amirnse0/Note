package com.abbas.core.data.reopsitory

import com.abbas.note.core.model.Note
import kotlinx.coroutines.flow.Flow

interface NoteRepository {
    suspend fun insertNote(note: Note): Long
    suspend fun updateNote(note: Note)
    suspend fun deleteNote(note: Note)
    suspend fun emptyTrash()
    suspend fun getNoteById(noteId: Int): Note?
    suspend fun insertNoteWithLabels(note: Note, labelIds: List<Int>): Long
    suspend fun updateNoteWithLabels(note: Note, labelIds: List<Int>)
    suspend fun storePhotos(noteId: Long, photos: List<com.abbas.note.core.model.Photo>)
    suspend fun storeVoices(noteId: Long, voices: List<com.abbas.note.core.model.Voice>)
    fun getAllNotes(): Flow<List<Note>>
    fun getNotesInFolder(folderId: Int): Flow<List<Note>>
    fun getNotesByLabel(labelId: Int): Flow<List<Note>>
    fun searchNotes(query: String): Flow<List<Note>>
    fun getAllNoteLabelCrossRefs(): Flow<List<Pair<Long, Long>>>
}