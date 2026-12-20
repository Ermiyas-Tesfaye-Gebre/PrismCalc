package com.prismcalc.app.domain.model

data class MemorySlot(
    val id: Long = 0L,
    val name: String,
    val value: String,
    val description: String = "",
    val isQuickRegister: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)
