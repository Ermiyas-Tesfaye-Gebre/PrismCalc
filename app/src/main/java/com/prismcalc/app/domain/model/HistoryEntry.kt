package com.prismcalc.app.domain.model

data class HistoryEntry(
    val id: Long = 0L,
    val expression: String,
    val result: String,
    val mode: CalculatorMode,
    val angleUnit: AngleUnit,
    val label: String = "",
    val note: String = "",
    val isPinned: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
