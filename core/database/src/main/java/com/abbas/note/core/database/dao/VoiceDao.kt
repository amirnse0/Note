package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abbas.note.core.database.model.VoiceEntity

@Dao
interface VoiceDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertVoices(voices: List<VoiceEntity>)

    @Query("SELECT * FROM voice WHERE note_id = :noteId")
    suspend fun getVoicesForNote(noteId: Long): List<VoiceEntity>

    @Query("DELETE FROM voice WHERE note_id = :noteId")
    suspend fun deleteVoicesForNote(noteId: Long)
}
