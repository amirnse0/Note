package com.abbas.core.data.reopsitory

import com.abbas.note.core.database.dao.NoteDao
import com.abbas.note.core.database.dao.PhotoDao
import com.abbas.note.core.database.dao.VoiceDao
import com.abbas.note.core.database.model.PhotoEntity
import com.abbas.note.core.database.model.VoiceEntity
import com.abbas.note.core.database.model.asEntityModel
import com.abbas.note.core.database.model.asExternalModel
import com.abbas.note.core.model.Note
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class DefaultNoteRepository @Inject constructor(
    private val noteDao: NoteDao,
    private val photoDao: PhotoDao,
    private val voiceDao: VoiceDao
): NoteRepository {
    override suspend fun insertNote(note: Note): Long {
        return noteDao.insertNote(note.asEntityModel())
    }

    override suspend fun updateNote(note: Note) {
        noteDao.updateNote(note.asEntityModel())
    }

    override suspend fun deleteNote(note: Note) {
        note.photos.forEach {
            try {
                val file = java.io.File(it.path)
                if (file.exists()) file.delete()
            } catch (e: Exception) {}
        }
        note.voices.forEach {
            try {
                val file = java.io.File(it.path)
                if (file.exists()) file.delete()
            } catch (e: Exception) {}
        }
        noteDao.deleteNote(note.asEntityModel())
    }

    override suspend fun emptyTrash() {
        val deletedNotes = noteDao.getDeletedNotes()
        deletedNotes.forEach { noteWithPhotos ->
            noteWithPhotos.photos.forEach { photo ->
                try {
                    val file = java.io.File(photo.path)
                    if (file.exists()) file.delete()
                } catch (e: Exception) {}
            }
            noteWithPhotos.voices.forEach { voice ->
                try {
                    val file = java.io.File(voice.path)
                    if (file.exists()) file.delete()
                } catch (e: Exception) {}
            }
        }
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
        val existingPhotos = photoDao.getPhotosForNote(noteId)
        val newPhotoPaths = photos.map { it.path }
        val photosToDelete = existingPhotos.filter { it.path !in newPhotoPaths }
        
        photosToDelete.forEach {
            try {
                val file = java.io.File(it.path)
                if (file.exists()) file.delete()
            } catch (e: Exception) {}
        }

        photoDao.deletePhotosForNote(noteId)
        if (photos.isNotEmpty()) {
            val photoEntities = photos.map { it.copy(noteId = noteId).asEntityModel() }
            photoDao.insertPhotos(photoEntities)
        }
    }

    override suspend fun storeVoices(noteId: Long, voices: List<com.abbas.note.core.model.Voice>) {
        val existingVoices = voiceDao.getVoicesForNote(noteId)
        val newVoicePaths = voices.map { it.path }
        val voicesToDelete = existingVoices.filter { it.path !in newVoicePaths }
        
        voicesToDelete.forEach {
            try {
                val file = java.io.File(it.path)
                if (file.exists()) file.delete()
            } catch (e: Exception) {}
        }

        voiceDao.deleteVoicesForNote(noteId)
        if (voices.isNotEmpty()) {
            val voiceEntities = voices.map { it.copy(noteId = noteId).asEntityModel() }
            voiceDao.insertVoices(voiceEntities)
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