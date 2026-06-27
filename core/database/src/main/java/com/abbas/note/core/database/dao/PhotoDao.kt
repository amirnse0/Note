package com.abbas.note.core.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.abbas.note.core.database.model.PhotoEntity

@Dao
interface PhotoDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPhotos(photos: List<PhotoEntity>)

    @Query("SELECT * FROM photo WHERE note_id = :noteId")
    suspend fun getPhotosForNote(noteId: Long): List<PhotoEntity>

    @Query("DELETE FROM photo WHERE id = :id")
    suspend fun deletePhoto(id: Long)

    @Query("DELETE FROM photo WHERE note_id = :noteId")
    suspend fun deletePhotosForNote(noteId: Long)
}
