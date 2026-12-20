package com.prismcalc.app.domain.usecase

import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.HistoryEntry
import com.prismcalc.app.domain.repository.HistoryRepository
import javax.inject.Inject

class SaveHistoryEntryUseCase @Inject constructor(
    private val historyRepository: HistoryRepository
) {
    suspend operator fun invoke(
        expression: String,
        result: String,
        mode: CalculatorMode,
        angleUnit: AngleUnit
    ): Long {
        return historyRepository.addEntry(
            HistoryEntry(
                expression = expression,
                result = result,
                mode = mode,
                angleUnit = angleUnit,
                timestamp = System.currentTimeMillis()
            )
        )
    }
}
