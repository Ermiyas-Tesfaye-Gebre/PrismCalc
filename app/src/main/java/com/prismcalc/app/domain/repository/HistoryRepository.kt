package com.prismcalc.app.domain.repository

import com.prismcalc.app.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeHistory(query: String = "", pinnedOnly: Boolean = false): Flow<List<HistoryEntry>>
    suspend fun addEntry(entry: HistoryEntry): Long
    suspend fun updatePin(id: Long, isPinned: Boolean)
    suspend fun updateMetadata(id: Long, label: String, note: String)
    suspend fun deleteById(id: Long)
    suspend fun clearUnpinned()
    suspend fun clearAll()
}
