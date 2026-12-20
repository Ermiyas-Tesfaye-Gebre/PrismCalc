package com.prismcalc.app.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "calculation_history",
    indices = [
        Index(value = ["is_pinned"]),
        Index(value = ["timestamp"])
    ]
)
data class HistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val expression: String,
    val result: String,
    val mode: String,
    @ColumnInfo(name = "angle_unit")
    val angleUnit: String,
    val label: String = "",
    val note: String = "",
    @ColumnInfo(name = "is_pinned")
    val isPinned: Boolean = false,
    val timestamp: Long
)
