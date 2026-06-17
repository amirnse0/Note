package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.abbas.note.core.database.model.LabelEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LabelDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLabel(vararg labels: LabelEntity): Int

    @Delete
    suspend fun deleteLabel(vararg labels: LabelEntity): Int

    @Update
    suspend fun updateLabel(vararg labels: LabelEntity): Int

    @Query("SELECT * FROM label")
    fun loadLabels(): Flow<List<LabelEntity>>

    @Query("SELECT * FROM label WHERE id = :id")
    suspend fun getLabelById(id: Int): LabelEntity?

    @Query("""
        SELECT label.* FROM label 
        INNER JOIN note_label_cross_ref 
        ON label.id = note_label_cross_ref.label_id 
        WHERE note_label_cross_ref.note_id = :noteId
    """)
    fun getLabelsByNoteId(noteId: Int): Flow<List<LabelEntity>>
}