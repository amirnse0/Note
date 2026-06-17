package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.abbas.note.core.database.model.NoteEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNote(vararg note: NoteEntity): Int

    @Delete
    suspend fun deleteNote(vararg note: NoteEntity): Int

    @Update
    suspend fun updateNote(vararg note: NoteEntity): Int

    @Query("SELECT * FROM note WHERE folder_id = :folderId")
    fun getNotesInFolder(folderId: Int): Flow<List<NoteEntity>>

    @Query("""
        SELECT note.* FROM note 
        INNER JOIN note_label_cross_ref 
        ON note.id = note_label_cross_ref.note_id 
        WHERE note_label_cross_ref.label_id = :labelId
    """)
    fun getNotesByLabel(labelId: Int): Flow<List<NoteEntity>>

    @Query("SELECT * FROM note WHERE id = :id")
    suspend fun getNoteById(id: Int): NoteEntity?

    @Query("SELECT * FROM note ORDER BY id DESC")
    fun getAllNotes(): Flow<List<NoteEntity>>
}