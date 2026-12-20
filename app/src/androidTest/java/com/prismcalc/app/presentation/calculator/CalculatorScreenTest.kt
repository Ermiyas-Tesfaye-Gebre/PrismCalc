package com.prismcalc.app.presentation.calculator

import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.remember
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.google.common.truth.Truth.assertThat
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.DarkModePreference
import com.prismcalc.app.domain.model.UserPreferences
import com.prismcalc.app.presentation.theme.PrismCalcTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class CalculatorScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun calculatorScreen_displaysModeSwitcherAndTriggersScientificSwitch() {
        var selectedMode: CalculatorMode? = null

        composeTestRule.setContent {
            PrismCalcTheme(
                themeStyle = AppThemeStyle.OBSIDIAN,
                darkModePreference = DarkModePreference.DARK
            ) {
                CalculatorScreen(
                    state = CalculatorUiState(
                        expression = "12+8",
                        cursor = 4,
                        previewText = "20",
                        preferences = UserPreferences(calculatorMode = CalculatorMode.SIMPLE)
                    ),
                    snackbarHostState = remember { SnackbarHostState() },
                    onInsertToken = { _, _ -> },
                    onSmartParen = {},
                    onToggleSign = {},
                    onBackspace = {},
                    onClearAll = {},
                    onEvaluate = {},
                    onCursorChange = {},
                    onUndo = {},
                    onRedo = {},
                    onCopyResult = {},
                    onInsertAnswer = {},
                    onSelectMode = { selectedMode = it },
                    onCycleAngleUnit = {},
                    onToggleSecond = {},
                    onToggleHyperbolic = {},
                    onMemoryClear = {},
                    onMemoryRecall = {},
                    onMemoryAdd = {},
                    onMemorySubtract = {},
                    onMemoryStore = {},
                    onOpenMemorySheet = {},
                    onSaveNamedSlot = { _, _, _ -> },
                    onInsertMemorySlot = {},
                    onAdjustMemorySlot = { _, _ -> },
                    onRenameMemorySlot = { _, _, _ -> },
                    onDeleteMemorySlot = {},
                    onOpenHistorySheet = {},
                    onHistorySearchQueryChange = {},
                    onHistoryPinnedOnlyChange = {},
                    onRecallHistoryExpression = {},
                    onInsertHistoryResult = {},
                    onToggleHistoryPin = {},
                    onSaveHistoryMetadata = { _, _, _ -> },
                    onDeleteHistoryEntry = {},
                    onClearUnpinnedHistory = {},
                    onOpenSettingsSheet = {},
                    onSelectTheme = {},
                    onSelectDarkMode = {},
                    onSelectPrecision = {},
                    onToggleGrouping = {},
                    onToggleSuperscript = {},
                    onToggleHaptics = {},
                    onToggleSound = {},
                    onToggleRestoreSession = {},
                    onClearAllData = {}
                )
            }
        }

        composeTestRule.onNodeWithText("20").assertIsDisplayed()
        composeTestRule.onNodeWithText("Scientific").performClick()
        assertThat(selectedMode).isEqualTo(CalculatorMode.SCIENTIFIC)
    }
}
