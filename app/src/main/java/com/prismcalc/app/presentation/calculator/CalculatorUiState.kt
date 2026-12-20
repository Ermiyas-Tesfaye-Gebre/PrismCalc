package com.prismcalc.app.presentation.calculator

import com.prismcalc.app.domain.engine.ExpressionState
import com.prismcalc.app.domain.model.HistoryEntry
import com.prismcalc.app.domain.model.MemorySlot
import com.prismcalc.app.domain.model.UserPreferences
import com.prismcalc.app.presentation.feedback.KeyFeedbackType

data class CalculatorUiState(
    val expression: String = "",
    val cursor: Int = 0,
    val unclosedParensCount: Int = 0,
    val previewText: String = "",
    val previewPlainValue: String = "",
    val isError: Boolean = false,
    val justEvaluated: Boolean = false,
    val preferences: UserPreferences = UserPreferences(),
    val historyEntries: List<HistoryEntry> = emptyList(),
    val historySearchQuery: String = "",
    val historyPinnedOnly: Boolean = false,
    val memorySlots: List<MemorySlot> = emptyList(),
    val canUndo: Boolean = false,
    val canRedo: Boolean = false,
    val isHistorySheetOpen: Boolean = false,
    val isMemorySheetOpen: Boolean = false,
    val isSettingsSheetOpen: Boolean = false
) {
    val expressionState: ExpressionState
        get() = ExpressionState(expression, cursor)

    val activeMemoryLabel: String?
        get() = preferences.quickMemoryValue.takeIf { it.isNotEmpty() && it != "0" }

    val currentNumericPlainValue: String?
        get() = when {
            previewPlainValue.isNotEmpty() && !isError -> previewPlainValue
            justEvaluated && expression.isNotEmpty() -> expression.replace(",", "").replace("−", "-")
            preferences.lastAnswer.isNotEmpty() -> preferences.lastAnswer
            else -> null
        }
}

sealed interface CalculatorEvent {
    data class CopyToClipboard(val value: String, val message: String) : CalculatorEvent
    data class ShowMessage(val message: String) : CalculatorEvent
    data class Feedback(val type: KeyFeedbackType) : CalculatorEvent
}
