package com.prismcalc.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        HistoryEntity::class,
        MemorySlotEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class PrismCalcDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao
    abstract fun memorySlotDao(): MemorySlotDao

    companion object {
        const val DATABASE_NAME = "prismcalc.db"
    }
}
