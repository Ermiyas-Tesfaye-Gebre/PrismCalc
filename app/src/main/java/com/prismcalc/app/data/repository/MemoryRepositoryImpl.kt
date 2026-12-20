package com.prismcalc.app.data.repository

import com.prismcalc.app.data.local.MemorySlotDao
import com.prismcalc.app.data.mapper.toDomain
import com.prismcalc.app.data.mapper.toEntity
import com.prismcalc.app.di.IoDispatcher
import com.prismcalc.app.domain.model.MemorySlot
import com.prismcalc.app.domain.repository.MemoryRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MemoryRepositoryImpl @Inject constructor(
    private val memorySlotDao: MemorySlotDao,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : MemoryRepository {

    override fun observeNamedSlots(): Flow<List<MemorySlot>> =
        memorySlotDao.observeAll().map { entities -> entities.map { it.toDomain() } }

    override suspend fun upsertSlot(slot: MemorySlot): Long = withContext(ioDispatcher) {
        memorySlotDao.upsert(slot.toEntity())
    }

    override suspend fun updateSlotValue(id: Long, newValue: String) = withContext(ioDispatcher) {
        memorySlotDao.updateValue(id, newValue, System.currentTimeMillis())
    }

    override suspend fun renameSlot(id: Long, newName: String, newDescription: String) =
        withContext(ioDispatcher) {
            memorySlotDao.rename(id, newName.trim(), newDescription.trim(), System.currentTimeMillis())
        }

    override suspend fun deleteSlot(id: Long) = withContext(ioDispatcher) {
        memorySlotDao.deleteById(id)
    }

    override suspend fun clearAllSlots() = withContext(ioDispatcher) {
        memorySlotDao.clearAll()
    }
}
