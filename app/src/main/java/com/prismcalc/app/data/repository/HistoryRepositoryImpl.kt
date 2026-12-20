package com.prismcalc.app.data.repository

import com.prismcalc.app.data.local.HistoryDao
import com.prismcalc.app.data.mapper.toDomain
import com.prismcalc.app.data.mapper.toEntity
import com.prismcalc.app.di.IoDispatcher
import com.prismcalc.app.domain.model.HistoryEntry
import com.prismcalc.app.domain.repository.HistoryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HistoryRepositoryImpl @Inject constructor(
    private val historyDao: HistoryDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : HistoryRepository {

    override fun observeHistory(query: String, pinnedOnly: Boolean): Flow<List<HistoryEntry>> =
        historyDao.observeHistory(query.trim(), pinnedOnly)
            .map { entities -> entities.map { it.toDomain() } }

    override suspend fun addEntry(entry: HistoryEntry): Long = withContext(ioDispatcher) {
        historyDao.insert(entry.toEntity())
    }

    override suspend fun updatePin(id: Long, isPinned: Boolean) = withContext(ioDispatcher) {
        historyDao.updatePin(id, isPinned)
    }

    override suspend fun updateMetadata(id: Long, label: String, note: String) =
        withContext(ioDispatcher) {
            historyDao.updateMetadata(id, label.trim(), note.trim())
        }

    override suspend fun deleteById(id: Long) = withContext(ioDispatcher) {
        historyDao.deleteById(id)
    }

    override suspend fun clearUnpinned() = withContext(ioDispatcher) {
        historyDao.clearUnpinned()
    }

    override suspend fun clearAll() = withContext(ioDispatcher) {
        historyDao.clearAll()
    }
}
