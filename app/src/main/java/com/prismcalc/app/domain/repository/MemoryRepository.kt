package com.prismcalc.app.domain.repository

import com.prismcalc.app.domain.model.MemorySlot
import kotlinx.coroutines.flow.Flow

interface MemoryRepository {
    fun observeNamedSlots(): Flow<List<MemorySlot>>
    suspend fun upsertSlot(slot: MemorySlot): Long
    suspend fun updateSlotValue(id: Long, newValue: String)
    suspend fun renameSlot(id: Long, newName: String, newDescription: String)
    suspend fun deleteSlot(id: Long)
    suspend fun clearAllSlots()
}
