package com.prismcalc.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface MemorySlotDao {

    @Query("SELECT * FROM memory_slots ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<MemorySlotEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(entity: MemorySlotEntity): Long

    @Query("UPDATE memory_slots SET value = :newValue, updated_at = :updatedAt WHERE id = :id")
    suspend fun updateValue(id: Long, newValue: String, updatedAt: Long)

    @Query("UPDATE memory_slots SET name = :newName, description = :newDescription, updated_at = :updatedAt WHERE id = :id")
    suspend fun rename(id: Long, newName: String, newDescription: String, updatedAt: Long)

    @Query("DELETE FROM memory_slots WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM memory_slots")
    suspend fun clearAll()
}
