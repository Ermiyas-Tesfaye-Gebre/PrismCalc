package com.prismcalc.app.presentation.calculator

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.prismcalc.app.domain.engine.CalculationResult
import com.prismcalc.app.domain.engine.ExpressionEditor
import com.prismcalc.app.domain.engine.ExpressionState
import com.prismcalc.app.domain.engine.MathErrorKind
import com.prismcalc.app.domain.engine.NumberFormatter
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.DarkModePreference
import com.prismcalc.app.domain.model.HistoryEntry
import com.prismcalc.app.domain.model.MemorySlot
import com.prismcalc.app.domain.model.UserPreferences
import com.prismcalc.app.domain.repository.HistoryRepository
import com.prismcalc.app.domain.repository.MemoryRepository
import com.prismcalc.app.domain.repository.PreferencesRepository
import com.prismcalc.app.domain.usecase.EvaluateExpressionUseCase
import com.prismcalc.app.domain.usecase.ManageMemoryUseCase
import com.prismcalc.app.domain.usecase.SaveHistoryEntryUseCase
import com.prismcalc.app.presentation.feedback.KeyFeedbackType
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class CalculatorViewModel @Inject constructor(
    private val evaluateExpression: EvaluateExpressionUseCase,
    private val saveHistoryEntry: SaveHistoryEntryUseCase,
    private val manageMemory: ManageMemoryUseCase,
    private val historyRepository: HistoryRepository,
    private val memoryRepository: MemoryRepository,
    private val preferencesRepository: PreferencesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(CalculatorUiState())
    val uiState: StateFlow<CalculatorUiState> = _uiState.asStateFlow()

    private val _events = Channel<CalculatorEvent>(Channel.BUFFERED)
    val events = _events.receiveAsFlow()

    private val historyQueryFlow = MutableStateFlow("")
    private val historyPinnedFlow = MutableStateFlow(false)
    private val sessionSnapshotFlow = MutableStateFlow<Triple<String, Int, String>?>(null)

    private val undoStack = ArrayDeque<ExpressionState>()
    private val redoStack = ArrayDeque<ExpressionState>()
    private var hasRestoredSession = false

    init {
        observePreferences()
        observeHistory()
        observeMemorySlots()
        observeSessionAutosave()
    }

    private fun observePreferences() {
        viewModelScope.launch {
            preferencesRepository.preferences.collect { prefs ->
                _uiState.update { current ->
                    val shouldRestore = !hasRestoredSession && prefs.restoreLastSession
                    hasRestoredSession = true
                    val nextExpr = if (shouldRestore) prefs.lastExpression else current.expression
                    val nextCursor = if (shouldRestore) {
                        prefs.lastCursorPosition.coerceIn(0, nextExpr.length)
                    } else {
                        current.cursor.coerceIn(0, nextExpr.length)
                    }
                    recalculateState(
                        current.copy(
                            expression = nextExpr,
                            cursor = nextCursor,
                            preferences = prefs
                        ),
                        showSyntaxErrors = false
                    )
                }
            }
        }
    }

    private fun observeHistory() {
        viewModelScope.launch {
            combine(historyQueryFlow, historyPinnedFlow) { query, pinnedOnly ->
                query to pinnedOnly
            }
                .flatMapLatest { (query, pinnedOnly) ->
                    historyRepository.observeHistory(query, pinnedOnly)
                }
                .collect { entries ->
                    _uiState.update { it.copy(historyEntries = entries) }
                }
        }
    }

    private fun observeMemorySlots() {
        viewModelScope.launch {
            memoryRepository.observeNamedSlots().collect { slots ->
                _uiState.update { it.copy(memorySlots = slots) }
            }
        }
    }

    private fun observeSessionAutosave() {
        viewModelScope.launch {
            sessionSnapshotFlow
                .debounce(250L)
                .distinctUntilChanged()
                .collect { snapshot ->
                    if (snapshot != null && _uiState.value.preferences.restoreLastSession) {
                        preferencesRepository.saveSessionSnapshot(
                            expression = snapshot.first,
                            cursor = snapshot.second,
                            lastAnswer = snapshot.third
                        )
                    }
                }
        }
    }

    fun onInsertToken(token: String, feedbackType: KeyFeedbackType = KeyFeedbackType.KEY_TAP) {
        emitFeedback(feedbackType)
        _uiState.update { state ->
            pushUndo(state.expressionState)
            val isFreshStart = state.justEvaluated &&
                state.cursor == state.expression.length &&
                !isContinuationOperator(token)
            val base = if (isFreshStart) ExpressionState("", 0) else state.expressionState
            val updated = ExpressionEditor.insertAtCursor(base, token)
            applyExpressionUpdate(state, updated, justEvaluated = false)
        }
    }

    fun onSmartParenthesis() {
        emitFeedback(KeyFeedbackType.KEY_TAP)
        _uiState.update { state ->
            pushUndo(state.expressionState)
            val base = if (state.justEvaluated && state.cursor == state.expression.length) {
                ExpressionState("", 0)
            } else {
                state.expressionState
            }
            val updated = ExpressionEditor.insertSmartParenthesis(base)
            applyExpressionUpdate(state, updated, justEvaluated = false)
        }
    }

    fun onToggleSign() {
        emitFeedback(KeyFeedbackType.KEY_TAP)
        _uiState.update { state ->
            pushUndo(state.expressionState)
            val updated = ExpressionEditor.toggleSign(state.expressionState)
            applyExpressionUpdate(state, updated, justEvaluated = false)
        }
    }

    fun onBackspace() {
        val current = _uiState.value
        if (current.expression.isEmpty() || current.cursor == 0) return
        emitFeedback(KeyFeedbackType.KEY_TAP)
        _uiState.update { state ->
            pushUndo(state.expressionState)
            val updated = ExpressionEditor.deleteBeforeCursor(state.expressionState)
            applyExpressionUpdate(state, updated, justEvaluated = false)
        }
    }

    fun onClearAll() {
        emitFeedback(KeyFeedbackType.CLEAR)
        _uiState.update { state ->
            if (state.expression.isNotEmpty()) {
                pushUndo(state.expressionState)
            }
            applyExpressionUpdate(state, ExpressionState("", 0), justEvaluated = false)
        }
    }

    fun onCursorChange(newCursor: Int) {
        _uiState.update { state ->
            val clamped = newCursor.coerceIn(0, state.expression.length)
            state.copy(cursor = clamped, justEvaluated = false)
        }
    }

    fun onUndo() {
        val previous = undoStack.removeLastOrNull() ?: return
        emitFeedback(KeyFeedbackType.TOGGLE)
        _uiState.update { state ->
            redoStack.addLast(state.expressionState)
            applyExpressionUpdate(
                state = state,
                next = previous,
                justEvaluated = false,
                queueSnapshot = true
            )
        }
    }

    fun onRedo() {
        val restored = redoStack.removeLastOrNull() ?: return
        emitFeedback(KeyFeedbackType.TOGGLE)
        _uiState.update { state ->
            undoStack.addLast(state.expressionState)
            applyExpressionUpdate(
                state = state,
                next = restored,
                justEvaluated = false,
                queueSnapshot = true
            )
        }
    }

    fun onEvaluate() {
        val state = _uiState.value
        if (state.expression.isBlank()) return

        val prefs = state.preferences
        val result = evaluateExpression(
            expression = state.expression,
            angleUnit = prefs.angleUnit,
            lastAnswer = prefs.lastAnswer,
            decimalPrecision = prefs.decimalPrecision,
            useGroupingSeparator = prefs.useGroupingSeparator,
            useScientificSuperscript = prefs.useScientificSuperscript
        )

        when (result) {
            is CalculationResult.Empty -> Unit
            is CalculationResult.Error -> {
                emitFeedback(KeyFeedbackType.CLEAR)
                _uiState.update {
                    it.copy(
                        previewText = result.message,
                        previewPlainValue = "",
                        isError = true,
                        justEvaluated = false
                    )
                }
            }
            is CalculationResult.Success -> {
                emitFeedback(KeyFeedbackType.EQUALS)
                val formattedExpr = buildString {
                    append(NumberFormatter.formatExpressionForDisplay(state.expression, prefs.useGroupingSeparator))
                    if (result.autoClosedParens > 0) append(")".repeat(result.autoClosedParens))
                }
                val newAnswer = result.plainValue
                val displayResult = result.formatted
                val editableResult = result.plainValue.replace("-", "−")

                pushUndo(state.expressionState)
                _uiState.update { current ->
                    val updatedPrefs = current.preferences.copy(lastAnswer = newAnswer)
                    current.copy(
                        expression = editableResult,
                        cursor = editableResult.length,
                        unclosedParensCount = 0,
                        previewText = displayResult,
                        previewPlainValue = newAnswer,
                        isError = false,
                        justEvaluated = true,
                        preferences = updatedPrefs,
                        canUndo = undoStack.isNotEmpty(),
                        canRedo = redoStack.isNotEmpty()
                    )
                }

                sessionSnapshotFlow.value = Triple(editableResult, editableResult.length, newAnswer)

                // Avoid storing trivial single-number echoes in history
                if (formattedExpr.replace(",", "") != displayResult.replace(",", "")) {
                    viewModelScope.launch {
                        saveHistoryEntry(
                            expression = formattedExpr,
                            result = displayResult,
                            mode = prefs.calculatorMode,
                            angleUnit = prefs.angleUnit
                        )
                    }
                }
                viewModelScope.launch {
                    preferencesRepository.saveSessionSnapshot(
                        expression = editableResult,
                        cursor = editableResult.length,
                        lastAnswer = newAnswer
                    )
                }
            }
        }
    }

    fun onInsertAnswer() {
        val ans = _uiState.value.preferences.lastAnswer
        if (ans.isEmpty()) return
        onInsertToken("Ans", KeyFeedbackType.KEY_TAP)
    }

    fun onCopyResult() {
        val state = _uiState.value
        val copyValue = when {
            state.previewPlainValue.isNotEmpty() && !state.isError -> state.previewPlainValue
            state.expression.isNotEmpty() -> state.expression.replace("−", "-")
            else -> return
        }
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch {
            _events.send(CalculatorEvent.CopyToClipboard(copyValue, "Copied $copyValue"))
        }
    }

    // --- Mode & Angle ---
    fun onSelectMode(mode: CalculatorMode) {
        if (_uiState.value.preferences.calculatorMode == mode) return
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch { preferencesRepository.setCalculatorMode(mode) }
    }

    fun onToggleMode() {
        onSelectMode(_uiState.value.preferences.calculatorMode.toggled())
    }

    fun onCycleAngleUnit() {
        emitFeedback(KeyFeedbackType.TOGGLE)
        val next = _uiState.value.preferences.angleUnit.next()
        viewModelScope.launch { preferencesRepository.setAngleUnit(next) }
    }

    fun onToggleSecond() {
        emitFeedback(KeyFeedbackType.TOGGLE)
        val prefs = _uiState.value.preferences
        viewModelScope.launch {
            preferencesRepository.setFunctionToggles(
                isSecond = !prefs.isSecondFunctionActive,
                isHyperbolic = prefs.isHyperbolicActive
            )
        }
    }

    fun onToggleHyperbolic() {
        emitFeedback(KeyFeedbackType.TOGGLE)
        val prefs = _uiState.value.preferences
        viewModelScope.launch {
            preferencesRepository.setFunctionToggles(
                isSecond = prefs.isSecondFunctionActive,
                isHyperbolic = !prefs.isHyperbolicActive
            )
        }
    }

    // --- Quick Memory (MC / MR / M+ / M- / MS) ---
    fun onMemoryClear() {
        emitFeedback(KeyFeedbackType.CLEAR)
        viewModelScope.launch {
            preferencesRepository.setQuickMemoryValue("")
            _events.send(CalculatorEvent.ShowMessage("Memory cleared"))
        }
    }

    fun onMemoryRecall() {
        val mem = _uiState.value.preferences.quickMemoryValue
        if (mem.isEmpty()) return
        onInsertToken(mem.replace("-", "−"), KeyFeedbackType.KEY_TAP)
    }

    fun onMemoryAdd() {
        val current = _uiState.value.currentNumericPlainValue ?: return
        emitFeedback(KeyFeedbackType.TOGGLE)
        val updated = manageMemory.add(_uiState.value.preferences.quickMemoryValue, current)
        viewModelScope.launch {
            preferencesRepository.setQuickMemoryValue(updated)
            _events.send(CalculatorEvent.ShowMessage("M = $updated"))
        }
    }

    fun onMemorySubtract() {
        val current = _uiState.value.currentNumericPlainValue ?: return
        emitFeedback(KeyFeedbackType.TOGGLE)
        val updated = manageMemory.subtract(_uiState.value.preferences.quickMemoryValue, current)
        viewModelScope.launch {
            preferencesRepository.setQuickMemoryValue(updated)
            _events.send(CalculatorEvent.ShowMessage("M = $updated"))
        }
    }

    fun onMemoryStore() {
        val current = _uiState.value.currentNumericPlainValue ?: return
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch {
            preferencesRepository.setQuickMemoryValue(current)
            _events.send(CalculatorEvent.ShowMessage("Stored $current in M"))
        }
    }

    // --- Named Memory Vault ---
    fun onOpenMemorySheet(open: Boolean) {
        _uiState.update { it.copy(isMemorySheetOpen = open) }
    }

    fun onSaveNamedSlot(name: String, value: String, description: String) {
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch {
            manageMemory.saveNamedSlot(name, value, description)
            _events.send(CalculatorEvent.ShowMessage("Saved \"$name\""))
        }
    }

    fun onInsertMemorySlot(slot: MemorySlot) {
        onOpenMemorySheet(false)
        onInsertToken(slot.value.replace("-", "−"), KeyFeedbackType.KEY_TAP)
    }

    fun onAdjustMemorySlot(slot: MemorySlot, isAdd: Boolean) {
        val delta = _uiState.value.currentNumericPlainValue ?: return
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch {
            manageMemory.adjustNamedSlot(slot, delta, isAdd)
        }
    }

    fun onRenameMemorySlot(id: Long, newName: String, newDescription: String) {
        viewModelScope.launch { memoryRepository.renameSlot(id, newName, newDescription) }
    }

    fun onDeleteMemorySlot(slot: MemorySlot) {
        viewModelScope.launch { memoryRepository.deleteSlot(slot.id) }
    }

    // --- History Sheet ---
    fun onOpenHistorySheet(open: Boolean) {
        _uiState.update { it.copy(isHistorySheetOpen = open) }
    }

    fun onHistorySearchQueryChange(query: String) {
        historyQueryFlow.value = query
        _uiState.update { it.copy(historySearchQuery = query) }
    }

    fun onHistoryPinnedOnlyChange(pinnedOnly: Boolean) {
        historyPinnedFlow.value = pinnedOnly
        _uiState.update { it.copy(historyPinnedOnly = pinnedOnly) }
    }

    fun onRecallHistoryExpression(entry: HistoryEntry) {
        emitFeedback(KeyFeedbackType.TOGGLE)
        val cleanExpr = NumberFormatter.normalizeForEditor(entry.expression)
        _uiState.update { state ->
            pushUndo(state.expressionState)
            applyExpressionUpdate(
                state = state.copy(isHistorySheetOpen = false),
                next = ExpressionState(cleanExpr, cleanExpr.length),
                justEvaluated = false
            )
        }
    }

    fun onInsertHistoryResult(entry: HistoryEntry) {
        emitFeedback(KeyFeedbackType.KEY_TAP)
        val cleanResult = NumberFormatter.normalizeForEditor(entry.result)
        _uiState.update { it.copy(isHistorySheetOpen = false) }
        onInsertToken(cleanResult, KeyFeedbackType.KEY_TAP)
    }

    fun onToggleHistoryPin(entry: HistoryEntry) {
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch { historyRepository.updatePin(entry.id, !entry.isPinned) }
    }

    fun onSaveHistoryMetadata(id: Long, label: String, note: String) {
        viewModelScope.launch { historyRepository.updateMetadata(id, label, note) }
    }

    fun onDeleteHistoryEntry(entry: HistoryEntry) {
        viewModelScope.launch { historyRepository.deleteById(entry.id) }
    }

    fun onClearUnpinnedHistory() {
        emitFeedback(KeyFeedbackType.CLEAR)
        viewModelScope.launch {
            historyRepository.clearUnpinned()
            _events.send(CalculatorEvent.ShowMessage("Cleared unpinned history"))
        }
    }

    // --- Settings Sheet ---
    fun onOpenSettingsSheet(open: Boolean) {
        _uiState.update { it.copy(isSettingsSheetOpen = open) }
    }

    fun onSelectTheme(style: AppThemeStyle) {
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch { preferencesRepository.setThemeStyle(style) }
    }

    fun onSelectDarkMode(mode: DarkModePreference) {
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch { preferencesRepository.setDarkMode(mode) }
    }

    fun onSelectPrecision(precision: Int) {
        emitFeedback(KeyFeedbackType.TOGGLE)
        viewModelScope.launch { preferencesRepository.setDecimalPrecision(precision) }
    }

    fun onToggleGrouping(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setGroupingSeparator(enabled) }
    }

    fun onToggleSuperscript(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setScientificSuperscript(enabled) }
    }

    fun onToggleHaptics(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setHapticsEnabled(enabled) }
    }

    fun onToggleSound(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setSoundEnabled(enabled) }
    }

    fun onToggleRestoreSession(enabled: Boolean) {
        viewModelScope.launch { preferencesRepository.setRestoreLastSession(enabled) }
    }

    fun onClearAllData() {
        emitFeedback(KeyFeedbackType.CLEAR)
        viewModelScope.launch {
            historyRepository.clearAll()
            memoryRepository.clearAllSlots()
            preferencesRepository.setQuickMemoryValue("")
            _events.send(CalculatorEvent.ShowMessage("Cleared all saved history & memory"))
        }
    }

    // --- Helpers ---
    private fun applyExpressionUpdate(
        state: CalculatorUiState,
        next: ExpressionState,
        justEvaluated: Boolean,
        queueSnapshot: Boolean = true
    ): CalculatorUiState {
        val updated = recalculateState(
            state.copy(
                expression = next.text,
                cursor = next.safeCursor,
                justEvaluated = justEvaluated,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty()
            ),
            showSyntaxErrors = false
        )
        if (queueSnapshot) {
            sessionSnapshotFlow.value = Triple(
                updated.expression,
                updated.cursor,
                updated.preferences.lastAnswer
            )
        }
        return updated
    }

    private fun recalculateState(
        state: CalculatorUiState,
        showSyntaxErrors: Boolean
    ): CalculatorUiState {
        if (state.expression.isBlank()) {
            return state.copy(
                unclosedParensCount = 0,
                previewText = "",
                previewPlainValue = "",
                isError = false
            )
        }

        val prefs = state.preferences
        val unclosed = evaluateExpression.countUnclosedParens(state.expression)
        val result = evaluateExpression(
            expression = state.expression,
            angleUnit = prefs.angleUnit,
            lastAnswer = prefs.lastAnswer,
            decimalPrecision = prefs.decimalPrecision,
            useGroupingSeparator = prefs.useGroupingSeparator,
            useScientificSuperscript = prefs.useScientificSuperscript
        )

        return when (result) {
            is CalculationResult.Empty -> state.copy(
                unclosedParensCount = unclosed,
                previewText = "",
                previewPlainValue = "",
                isError = false
            )
            is CalculationResult.Success -> state.copy(
                unclosedParensCount = result.autoClosedParens,
                previewText = result.formatted,
                previewPlainValue = result.plainValue,
                isError = false
            )
            is CalculationResult.Error -> {
                val shouldDisplayError = showSyntaxErrors ||
                    result.kind == MathErrorKind.DIVISION_BY_ZERO ||
                    result.kind == MathErrorKind.DOMAIN ||
                    result.kind == MathErrorKind.UNDEFINED ||
                    result.kind == MathErrorKind.OVERFLOW
                state.copy(
                    unclosedParensCount = unclosed,
                    previewText = if (shouldDisplayError) result.message else "",
                    previewPlainValue = "",
                    isError = shouldDisplayError
                )
            }
        }
    }

    private fun pushUndo(snapshot: ExpressionState) {
        if (undoStack.lastOrNull() == snapshot) return
        undoStack.addLast(snapshot)
        if (undoStack.size > MAX_UNDO_STEPS) {
            undoStack.removeFirst()
        }
        redoStack.clear()
    }

    private fun isContinuationOperator(token: String): Boolean {
        return token in setOf("+", "−", "×", "÷", "^", "^2", "^3", "^(−1)", "%", "!", "mod")
    }

    private fun emitFeedback(type: KeyFeedbackType) {
        viewModelScope.launch { _events.send(CalculatorEvent.Feedback(type)) }
    }

    companion object {
        private const val MAX_UNDO_STEPS = 40
    }
}
