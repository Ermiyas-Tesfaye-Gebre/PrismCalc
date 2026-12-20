package com.prismcalc.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "memory_slots")
data class MemorySlotEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val name: String,
    val value: String,
    val description: String = "",
    @ColumnInfo(name = "updated_at")
    val updatedAt: Long
)
