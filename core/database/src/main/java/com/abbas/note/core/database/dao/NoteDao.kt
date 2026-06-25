package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.abbas.note.core.database.model.NoteEntity
import com.abbas.note.core.database.model.NoteLabelCrossRef
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(note: NoteEntity): Long

    @Delete
    suspend fun deleteNote(note: NoteEntity): Int

    @Update
    suspend fun updateNote(note: NoteEntity): Int

    @Query("SELECT * FROM note WHERE folder_id = :folderId")
    fun getNotesInFolder(folderId: Long): Flow<List<NoteEntity>>

    @Query("""
        SELECT note.* FROM note 
        INNER JOIN note_label_cross_ref 
        ON note.id = note_label_cross_ref.note_id 
        WHERE note_label_cross_ref.label_id = :labelId
    """)
    fun getNotesByLabel(labelId: Long): Flow<List<NoteEntity>>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getNoteById(id: Long): NoteEntity?

    @Query("SELECT * FROM note ORDER BY id DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertNoteLabelCrossRef(crossRef: NoteLabelCrossRef)

    @Transaction
    suspend fun addLabelsToNote(noteId: Long, labelIds: List<Long>): Long {
        labelIds.forEach { it ->
            insertNoteLabelCrossRef(NoteLabelCrossRef(noteId = noteId, labelId = it))
        }
        return noteId
    }
    
    @Transaction
    suspend fun insertNoteWithLabels(note: NoteEntity, labelIds: List<Long>): Long {
        val noteId = insertNote(note)
        addLabelsToNote(noteId = noteId, labelIds = labelIds)
        return noteId
    }

    @Query("DELETE FROM note_label_cross_ref WHERE note_id = :noteId")
    suspend fun deleteNoteLabelCrossRefs(noteId: Long)

    @Transaction
    suspend fun updateNoteWithLabels(note: NoteEntity, labelIds: List<Long>) {
        updateNote(note)
        deleteNoteLabelCrossRefs(note.id)
        addLabelsToNote(note.id, labelIds)
    }

    @Query("""
        SELECT note.* FROM note 
        JOIN note_fts ON note.id = note_fts.rowid 
        WHERE note_fts MATCH :searchQuery
    """)
    fun searchNotes(searchQuery: String): Flow<List<NoteEntity>>

    @Query("SELECT * FROM note_label_cross_ref")
    fun getAllNoteLabelCrossRefs(): Flow<List<NoteLabelCrossRef>>

    @Query("DELETE FROM note WHERE status = 'DELETED'")
    suspend fun deleteAllDeletedNotes()
}