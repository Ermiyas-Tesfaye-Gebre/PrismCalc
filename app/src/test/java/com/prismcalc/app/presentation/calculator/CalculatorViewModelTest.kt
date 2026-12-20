package com.prismcalc.app.presentation.calculator

import app.cash.turbine.test
import com.google.common.truth.Truth.assertThat
import com.prismcalc.app.domain.engine.MathEngine
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.UserPreferences
import com.prismcalc.app.domain.repository.HistoryRepository
import com.prismcalc.app.domain.repository.MemoryRepository
import com.prismcalc.app.domain.repository.PreferencesRepository
import com.prismcalc.app.domain.usecase.EvaluateExpressionUseCase
import com.prismcalc.app.domain.usecase.ManageMemoryUseCase
import com.prismcalc.app.domain.usecase.SaveHistoryEntryUseCase
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CalculatorViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private val prefsFlow = MutableStateFlow(UserPreferences())
    private val historyRepository: HistoryRepository = mockk(relaxed = true)
    private val memoryRepository: MemoryRepository = mockk(relaxed = true)
    private val preferencesRepository: PreferencesRepository = mockk(relaxed = true)

    private lateinit var viewModel: CalculatorViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        every { preferencesRepository.preferences } returns prefsFlow
        every { historyRepository.observeHistory(any(), any()) } returns flowOf(emptyList())
        every { memoryRepository.observeNamedSlots() } returns flowOf(emptyList())

        val mathEngine = MathEngine()
        viewModel = CalculatorViewModel(
            evaluateExpression = EvaluateExpressionUseCase(mathEngine),
            saveHistoryEntry = SaveHistoryEntryUseCase(historyRepository),
            manageMemory = ManageMemoryUseCase(memoryRepository),
            historyRepository = historyRepository,
            memoryRepository = memoryRepository,
            preferencesRepository = preferencesRepository
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `inserting expression updates live preview and evaluate saves to history`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.uiState.test {
            assertThat(awaitItem().expression).isEmpty()

            viewModel.onInsertToken("1")
            awaitItem()
            viewModel.onInsertToken("2")
            awaitItem()
            viewModel.onInsertToken("+")
            awaitItem()
            viewModel.onInsertToken("8")
            val liveState = awaitItem()
            assertThat(liveState.expression).isEqualTo("12+8")
            assertThat(liveState.previewText).isEqualTo("20")

            viewModel.onEvaluate()
            val evaluated = awaitItem()
            assertThat(evaluated.justEvaluated).isTrue()
            assertThat(evaluated.expression).isEqualTo("20")
            assertThat(evaluated.preferences.lastAnswer).isEqualTo("20")

            advanceUntilIdle()
            coVerify(exactly = 1) { historyRepository.addEntry(match { it.result == "20" }) }
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `undo and redo restore previous expression and cursor`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()

        viewModel.onInsertToken("5")
        viewModel.onInsertToken("+")
        viewModel.onInsertToken("3")
        assertThat(viewModel.uiState.value.expression).isEqualTo("5+3")

        viewModel.onUndo()
        assertThat(viewModel.uiState.value.expression).isEqualTo("5+")
        assertThat(viewModel.uiState.value.canRedo).isTrue()

        viewModel.onRedo()
        assertThat(viewModel.uiState.value.expression).isEqualTo("5+3")
    }

    @Test
    fun `selecting scientific mode persists preference`() = runTest {
        testDispatcher.scheduler.advanceUntilIdle()
        viewModel.onSelectMode(CalculatorMode.SCIENTIFIC)
        advanceUntilIdle()
        coVerify { preferencesRepository.setCalculatorMode(CalculatorMode.SCIENTIFIC) }
    }
}
