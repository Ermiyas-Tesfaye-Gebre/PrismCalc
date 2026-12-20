package com.prismcalc.app.data.mapper

import com.prismcalc.app.data.local.HistoryEntity
import com.prismcalc.app.data.local.MemorySlotEntity
import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.HistoryEntry
import com.prismcalc.app.domain.model.MemorySlot

fun HistoryEntity.toDomain(): HistoryEntry = HistoryEntry(
    id = id,
    expression = expression,
    result = result,
    mode = runCatching { CalculatorMode.valueOf(mode) }.getOrDefault(CalculatorMode.SIMPLE),
    angleUnit = runCatching { AngleUnit.valueOf(angleUnit) }.getOrDefault(AngleUnit.DEG),
    label = label,
    note = note,
    isPinned = isPinned,
    timestamp = timestamp
)

fun HistoryEntry.toEntity(): HistoryEntity = HistoryEntity(
    id = id,
    expression = expression,
    result = result,
    mode = mode.name,
    angleUnit = angleUnit.name,
    label = label,
    note = note,
    isPinned = isPinned,
    timestamp = timestamp
)

fun MemorySlotEntity.toDomain(): MemorySlot = MemorySlot(
    id = id,
    name = name,
    value = value,
    description = description,
    isQuickRegister = false,
    updatedAt = updatedAt
)

fun MemorySlot.toEntity(): MemorySlotEntity = MemorySlotEntity(
    id = id,
    name = name,
    value = value,
    description = description,
    updatedAt = updatedAt
)
