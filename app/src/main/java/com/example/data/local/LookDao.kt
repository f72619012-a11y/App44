package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface LookDao {
    @Query("SELECT * FROM looks ORDER BY createdAtMillis DESC")
    fun observeAllLooks(): Flow<List<LookEntity>>

    @Query("SELECT * FROM looks WHERE id = :id")
    fun observeLookById(id: Long): Flow<LookEntity?>

    @Query("SELECT sourceDocumentUri FROM looks WHERE sourceDocumentUri IS NOT NULL")
    suspend fun getSyncedDocumentUris(): List<String>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLook(look: LookEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLooks(looks: List<LookEntity>): List<Long>

    @Update
    suspend fun updateLook(look: LookEntity)

    @Query("DELETE FROM looks WHERE id = :id")
    suspend fun deleteLookById(id: Long)

    @Query("UPDATE looks SET isFavorite = :favorite WHERE id = :id")
    suspend fun setFavorite(id: Long, favorite: Boolean)

    @Query("UPDATE looks SET isClientLiked = :liked WHERE id = :id")
    suspend fun setClientLiked(id: Long, liked: Boolean)
}
