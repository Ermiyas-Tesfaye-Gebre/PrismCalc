package com.prismcalc.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface HistoryDao {

    @Query(
        """
        SELECT * FROM calculation_history
        WHERE (:pinnedOnly = 0 OR is_pinned = 1)
          AND (
              :query = ''
              OR expression LIKE '%' || :query || '%'
              OR result LIKE '%' || :query || '%'
              OR label LIKE '%' || :query || '%'
              OR note LIKE '%' || :query || '%'
          )
        ORDER BY is_pinned DESC, timestamp DESC
        """
    )
    fun observeHistory(query: String, pinnedOnly: Boolean): Flow<List<HistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: HistoryEntity): Long

    @Query("UPDATE calculation_history SET is_pinned = :isPinned WHERE id = :id")
    suspend fun updatePin(id: Long, isPinned: Boolean)

    @Query("UPDATE calculation_history SET label = :label, note = :note WHERE id = :id")
    suspend fun updateMetadata(id: Long, label: String, note: String)

    @Query("DELETE FROM calculation_history WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM calculation_history WHERE is_pinned = 0")
    suspend fun clearUnpinned()

    @Query("DELETE FROM calculation_history")
    suspend fun clearAll()
}
