package com.prismcalc.app.domain.usecase

import com.prismcalc.app.domain.engine.NumberFormatter
import com.prismcalc.app.domain.model.MemorySlot
import com.prismcalc.app.domain.repository.MemoryRepository
import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import javax.inject.Inject

class ManageMemoryUseCase @Inject constructor(
    private val memoryRepository: MemoryRepository
) {
    fun add(currentPlain: String, deltaPlain: String): String {
        val base = parseDecimal(currentPlain)
        val delta = parseDecimal(deltaPlain)
        return NumberFormatter.toPlainNormalized(base.add(delta, MC))
    }

    fun subtract(currentPlain: String, deltaPlain: String): String {
        val base = parseDecimal(currentPlain)
        val delta = parseDecimal(deltaPlain)
        return NumberFormatter.toPlainNormalized(base.subtract(delta, MC))
    }

    suspend fun saveNamedSlot(name: String, value: String, description: String): Long {
        val trimmedName = name.trim().ifEmpty { "M" }
        val normalized = NumberFormatter.toPlainNormalized(parseDecimal(value))
        return memoryRepository.upsertSlot(
            MemorySlot(
                name = trimmedName,
                value = normalized,
                description = description.trim(),
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun adjustNamedSlot(slot: MemorySlot, deltaPlain: String, isAdd: Boolean) {
        val next = if (isAdd) add(slot.value, deltaPlain) else subtract(slot.value, deltaPlain)
        memoryRepository.updateSlotValue(slot.id, next)
    }

    private fun parseDecimal(raw: String): BigDecimal {
        val cleaned = raw.replace(",", "").replace("−", "-").trim()
        return cleaned.toBigDecimalOrNull() ?: BigDecimal.ZERO
    }

    companion object {
        private val MC = MathContext(34, RoundingMode.HALF_EVEN)
    }
}
