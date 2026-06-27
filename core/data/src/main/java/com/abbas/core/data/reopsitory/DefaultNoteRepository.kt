package com.abbas.core.data.reopsitory

import com.abbas.note.core.database.dao.NoteDao
import com.abbas.note.core.database.dao.PhotoDao
import com.abbas.note.core.database.model.PhotoEntity
import com.abbas.note.core.database.model.asEntityModel
import com.abbas.note.core.database.model.asExternalModel
import com.abbas.note.core.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultNoteRepository @Inject constructor(
    private val noteDao: NoteDao,
    private val photoDao: PhotoDao
): NoteRepository {
    override suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(note.asEntityModel())
    }

    override suspend fun updateNote(note: Note) {
        noteDao.updateNote(note.asEntityModel())
    }

    override suspend fun deleteNote(note: Note) {
        noteDao.deleteNote(note.asEntityModel())
    }

    override suspend fun emptyTrash() {
        noteDao.deleteAllDeletedNotes()
    }

    override suspend fun getNoteById(noteId: Int): Note? {
        return noteDao.getNoteById(noteId.toLong())?.asExternalModel()
    }

    override suspend fun insertNoteWithLabels(
        note: Note,
        labelIds: List<Int>
    ): Long {
        return noteDao.insertNoteWithLabels(note.asEntityModel(), labelIds.map { it.toLong() })
    }

    override suspend fun updateNoteWithLabels(
        note: Note,
        labelIds: List<Int>
    ) {
        noteDao.updateNoteWithLabels(note.asEntityModel(), labelIds.map { it.toLong() })
    }

    override suspend fun storePhotos(noteId: Long, photos: List<com.abbas.note.core.model.Photo>) {
        photoDao.deletePhotosForNote(noteId)
        if (photos.isNotEmpty()) {
            val photoEntities = photos.map { it.copy(noteId = noteId).asEntityModel() }
            photoDao.insertPhotos(photoEntities)
        }
    }

    override fun getAllNotes(): Flow<List<Note>> {
        return noteDao.getAllNotes().map { noteEntities ->
            noteEntities.map { it.asExternalModel() }
        }
    }

    override fun getNotesInFolder(folderId: Int): Flow<List<Note>> {
        return noteDao.getNotesInFolder(folderId.toLong()).map { noteEntities ->
            noteEntities.map { it.asExternalModel() }
        }
    }

    override fun getNotesByLabel(labelId: Int): Flow<List<Note>> {
        return noteDao.getNotesByLabel(labelId.toLong()).map { noteEntities ->
            noteEntities.map { it.asExternalModel() }
        }
    }

    override fun searchNotes(query: String): Flow<List<Note>> {
        return noteDao.searchNotes(query).map { noteEntities ->
            noteEntities.map { it.asExternalModel() }
        }
    }

    override fun getAllNoteLabelCrossRefs(): Flow<List<Pair<Long, Long>>> {
        return noteDao.getAllNoteLabelCrossRefs().map { list ->
            list.map { it.noteId to it.labelId }
        }
    }
}