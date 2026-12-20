package com.prismcalc.app.presentation.calculator

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.res.Configuration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.prismcalc.app.domain.engine.NumberFormatter
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.presentation.components.AngleUnitChip
import com.prismcalc.app.presentation.components.CalculatorDisplay
import com.prismcalc.app.presentation.components.HistorySheet
import com.prismcalc.app.presentation.components.MemoryBar
import com.prismcalc.app.presentation.components.MemorySlotsSheet
import com.prismcalc.app.presentation.components.ModeSwitcherPill
import com.prismcalc.app.presentation.components.PrismBrandMark
import com.prismcalc.app.presentation.components.ScientificKeypad
import com.prismcalc.app.presentation.components.SettingsSheet
import com.prismcalc.app.presentation.components.SimpleKeypad
import com.prismcalc.app.presentation.feedback.rememberTactileFeedback
import com.prismcalc.app.presentation.theme.PrismTheme
import java.math.BigDecimal

@Composable
fun CalculatorRoute(
    viewModel: CalculatorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val tactileFeedback = rememberTactileFeedback()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel, uiState.preferences.hapticsEnabled, uiState.preferences.soundEnabled) {
        viewModel.events.collect { event ->
            when (event) {
                is CalculatorEvent.Feedback -> tactileFeedback.perform(
                    type = event.type,
                    hapticsEnabled = uiState.preferences.hapticsEnabled,
                    soundEnabled = uiState.preferences.soundEnabled
                )
                is CalculatorEvent.CopyToClipboard -> {
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("PrismCalc Result", event.value))
                    snackbarHostState.showSnackbar(event.message)
                }
                is CalculatorEvent.ShowMessage -> {
                    snackbarHostState.showSnackbar(event.message)
                }
            }
        }
    }

    CalculatorScreen(
        state = uiState,
        snackbarHostState = snackbarHostState,
        onInsertToken = viewModel::onInsertToken,
        onSmartParen = viewModel::onSmartParenthesis,
        onToggleSign = viewModel::onToggleSign,
        onBackspace = viewModel::onBackspace,
        onClearAll = viewModel::onClearAll,
        onEvaluate = viewModel::onEvaluate,
        onCursorChange = viewModel::onCursorChange,
        onUndo = viewModel::onUndo,
        onRedo = viewModel::onRedo,
        onCopyResult = viewModel::onCopyResult,
        onInsertAnswer = viewModel::onInsertAnswer,
        onSelectMode = viewModel::onSelectMode,
        onCycleAngleUnit = viewModel::onCycleAngleUnit,
        onToggleSecond = viewModel::onToggleSecond,
        onToggleHyperbolic = viewModel::onToggleHyperbolic,
        onMemoryClear = viewModel::onMemoryClear,
        onMemoryRecall = viewModel::onMemoryRecall,
        onMemoryAdd = viewModel::onMemoryAdd,
        onMemorySubtract = viewModel::onMemorySubtract,
        onMemoryStore = viewModel::onMemoryStore,
        onOpenMemorySheet = viewModel::onOpenMemorySheet,
        onSaveNamedSlot = viewModel::onSaveNamedSlot,
        onInsertMemorySlot = viewModel::onInsertMemorySlot,
        onAdjustMemorySlot = viewModel::onAdjustMemorySlot,
        onRenameMemorySlot = viewModel::onRenameMemorySlot,
        onDeleteMemorySlot = viewModel::onDeleteMemorySlot,
        onOpenHistorySheet = viewModel::onOpenHistorySheet,
        onHistorySearchQueryChange = viewModel::onHistorySearchQueryChange,
        onHistoryPinnedOnlyChange = viewModel::onHistoryPinnedOnlyChange,
        onRecallHistoryExpression = viewModel::onRecallHistoryExpression,
        onInsertHistoryResult = viewModel::onInsertHistoryResult,
        onToggleHistoryPin = viewModel::onToggleHistoryPin,
        onSaveHistoryMetadata = viewModel::onSaveHistoryMetadata,
        onDeleteHistoryEntry = viewModel::onDeleteHistoryEntry,
        onClearUnpinnedHistory = viewModel::onClearUnpinnedHistory,
        onOpenSettingsSheet = viewModel::onOpenSettingsSheet,
        onSelectTheme = viewModel::onSelectTheme,
        onSelectDarkMode = viewModel::onSelectDarkMode,
        onSelectPrecision = viewModel::onSelectPrecision,
        onToggleGrouping = viewModel::onToggleGrouping,
        onToggleSuperscript = viewModel::onToggleSuperscript,
        onToggleHaptics = viewModel::onToggleHaptics,
        onToggleSound = viewModel::onToggleSound,
        onToggleRestoreSession = viewModel::onToggleRestoreSession,
        onClearAllData = viewModel::onClearAllData
    )
}

@Composable
fun CalculatorScreen(
    state: CalculatorUiState,
    snackbarHostState: SnackbarHostState,
    onInsertToken: (String, com.prismcalc.app.presentation.feedback.KeyFeedbackType) -> Unit,
    onSmartParen: () -> Unit,
    onToggleSign: () -> Unit,
    onBackspace: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    onCursorChange: (Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onCopyResult: () -> Unit,
    onInsertAnswer: () -> Unit,
    onSelectMode: (CalculatorMode) -> Unit,
    onCycleAngleUnit: () -> Unit,
    onToggleSecond: () -> Unit,
    onToggleHyperbolic: () -> Unit,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryStore: () -> Unit,
    onOpenMemorySheet: (Boolean) -> Unit,
    onSaveNamedSlot: (String, String, String) -> Unit,
    onInsertMemorySlot: (com.prismcalc.app.domain.model.MemorySlot) -> Unit,
    onAdjustMemorySlot: (com.prismcalc.app.domain.model.MemorySlot, Boolean) -> Unit,
    onRenameMemorySlot: (Long, String, String) -> Unit,
    onDeleteMemorySlot: (com.prismcalc.app.domain.model.MemorySlot) -> Unit,
    onOpenHistorySheet: (Boolean) -> Unit,
    onHistorySearchQueryChange: (String) -> Unit,
    onHistoryPinnedOnlyChange: (Boolean) -> Unit,
    onRecallHistoryExpression: (com.prismcalc.app.domain.model.HistoryEntry) -> Unit,
    onInsertHistoryResult: (com.prismcalc.app.domain.model.HistoryEntry) -> Unit,
    onToggleHistoryPin: (com.prismcalc.app.domain.model.HistoryEntry) -> Unit,
    onSaveHistoryMetadata: (Long, String, String) -> Unit,
    onDeleteHistoryEntry: (com.prismcalc.app.domain.model.HistoryEntry) -> Unit,
    onClearUnpinnedHistory: () -> Unit,
    onOpenSettingsSheet: (Boolean) -> Unit,
    onSelectTheme: (com.prismcalc.app.domain.model.AppThemeStyle) -> Unit,
    onSelectDarkMode: (com.prismcalc.app.domain.model.DarkModePreference) -> Unit,
    onSelectPrecision: (Int) -> Unit,
    onToggleGrouping: (Boolean) -> Unit,
    onToggleSuperscript: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleRestoreSession: (Boolean) -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PrismTheme.colors
    val prefs = state.preferences
    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    val formattedMemoryLabel = remember(state.activeMemoryLabel, prefs.useGroupingSeparator, prefs.useScientificSuperscript) {
        state.activeMemoryLabel?.replace("−", "-")?.toBigDecimalOrNull()?.let { bd: BigDecimal ->
            NumberFormatter.format(
                value = bd,
                decimalPrecision = -1,
                useGrouping = prefs.useGroupingSeparator,
                useSuperscript = prefs.useScientificSuperscript
            )
        }
    }

    val formattedAnswerPreview = remember(prefs.lastAnswer, prefs.useGroupingSeparator, prefs.useScientificSuperscript) {
        prefs.lastAnswer.takeIf { it.isNotEmpty() }?.replace("−", "-")?.toBigDecimalOrNull()?.let { bd: BigDecimal ->
            NumberFormatter.format(
                value = bd,
                decimalPrecision = -1,
                useGrouping = prefs.useGroupingSeparator,
                useSuperscript = prefs.useScientificSuperscript
            )
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(colors.canvasBackground)
            .drawBehind {
                // Ambient prismatic aurora mesh behind calculator keys
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentGlow.copy(alpha = if (colors.isDark) 0.15f else 0.08f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.92f, size.height * 0.06f),
                        radius = size.maxDimension * 0.56f
                    ),
                    radius = size.maxDimension * 0.56f,
                    center = Offset(size.width * 0.92f, size.height * 0.06f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.equalsGradientEnd.copy(alpha = if (colors.isDark) 0.12f else 0.06f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.08f, size.height * 0.92f),
                        radius = size.maxDimension * 0.52f
                    ),
                    radius = size.maxDimension * 0.52f,
                    center = Offset(size.width * 0.08f, size.height * 0.92f)
                )
            }
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (isLandscape) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier
                        .weight(0.42f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    TopControlBar(
                        mode = CalculatorMode.SCIENTIFIC,
                        angleUnit = prefs.angleUnit,
                        pinnedCount = state.historyEntries.count { it.isPinned },
                        onSelectMode = onSelectMode,
                        onCycleAngleUnit = onCycleAngleUnit,
                        onOpenHistory = { onOpenHistorySheet(true) },
                        onOpenSettings = { onOpenSettingsSheet(true) },
                        showModeSwitcher = false
                    )
                    CalculatorDisplay(
                        rawExpression = state.expression,
                        rawCursor = state.cursor,
                        unclosedParensCount = state.unclosedParensCount,
                        previewText = state.previewText,
                        isError = state.isError,
                        justEvaluated = state.justEvaluated,
                        activeMemoryLabel = formattedMemoryLabel,
                        lastAnswerPreview = formattedAnswerPreview,
                        canUndo = state.canUndo,
                        canRedo = state.canRedo,
                        useGrouping = prefs.useGroupingSeparator,
                        onCursorChange = onCursorChange,
                        onUndo = onUndo,
                        onRedo = onRedo,
                        onBackspace = onBackspace,
                        onBackspaceLongPress = onClearAll,
                        onCopyResult = onCopyResult,
                        onInsertAnswer = onInsertAnswer,
                        onPullHistory = { onOpenHistorySheet(true) },
                        modifier = Modifier.weight(1f)
                    )
                    MemoryBar(
                        hasMemory = formattedMemoryLabel != null,
                        namedSlotCount = state.memorySlots.size,
                        onMemoryClear = onMemoryClear,
                        onMemoryRecall = onMemoryRecall,
                        onMemoryAdd = onMemoryAdd,
                        onMemorySubtract = onMemorySubtract,
                        onMemoryStore = onMemoryStore,
                        onOpenVault = { onOpenMemorySheet(true) }
                    )
                }

                ScientificKeypad(
                    isSecondActive = prefs.isSecondFunctionActive,
                    isHyperbolicActive = prefs.isHyperbolicActive,
                    onToggleSecond = onToggleSecond,
                    onToggleHyperbolic = onToggleHyperbolic,
                    onInsert = onInsertToken,
                    onToggleSign = onToggleSign,
                    onClearAll = onClearAll,
                    onEvaluate = onEvaluate,
                    modifier = Modifier
                        .weight(0.58f)
                        .fillMaxHeight()
                )
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                TopControlBar(
                    mode = prefs.calculatorMode,
                    angleUnit = prefs.angleUnit,
                    pinnedCount = state.historyEntries.count { it.isPinned },
                    onSelectMode = onSelectMode,
                    onCycleAngleUnit = onCycleAngleUnit,
                    onOpenHistory = { onOpenHistorySheet(true) },
                    onOpenSettings = { onOpenSettingsSheet(true) },
                    showModeSwitcher = true
                )

                val displayWeight = if (prefs.calculatorMode == CalculatorMode.SIMPLE) 0.34f else 0.25f
                val keypadWeight = if (prefs.calculatorMode == CalculatorMode.SIMPLE) 0.66f else 0.75f

                CalculatorDisplay(
                    rawExpression = state.expression,
                    rawCursor = state.cursor,
                    unclosedParensCount = state.unclosedParensCount,
                    previewText = state.previewText,
                    isError = state.isError,
                    justEvaluated = state.justEvaluated,
                    activeMemoryLabel = formattedMemoryLabel,
                    lastAnswerPreview = formattedAnswerPreview,
                    canUndo = state.canUndo,
                    canRedo = state.canRedo,
                    useGrouping = prefs.useGroupingSeparator,
                    onCursorChange = onCursorChange,
                    onUndo = onUndo,
                    onRedo = onRedo,
                    onBackspace = onBackspace,
                    onBackspaceLongPress = onClearAll,
                    onCopyResult = onCopyResult,
                    onInsertAnswer = onInsertAnswer,
                    onPullHistory = { onOpenHistorySheet(true) },
                    modifier = Modifier.weight(displayWeight)
                )

                MemoryBar(
                    hasMemory = formattedMemoryLabel != null,
                    namedSlotCount = state.memorySlots.size,
                    onMemoryClear = onMemoryClear,
                    onMemoryRecall = onMemoryRecall,
                    onMemoryAdd = onMemoryAdd,
                    onMemorySubtract = onMemorySubtract,
                    onMemoryStore = onMemoryStore,
                    onOpenVault = { onOpenMemorySheet(true) }
                )

                AnimatedContent(
                    targetState = prefs.calculatorMode,
                    transitionSpec = {
                        val toScientific = targetState == CalculatorMode.SCIENTIFIC
                        (slideInHorizontally(tween(240)) { w -> if (toScientific) w / 4 else -w / 4 } +
                            fadeIn(tween(220))) togetherWith
                            (slideOutHorizontally(tween(200)) { w -> if (toScientific) -w / 4 else w / 4 } +
                                fadeOut(tween(160)))
                    },
                    label = "modeKeypadTransition",
                    modifier = Modifier.weight(keypadWeight)
                ) { mode ->
                    when (mode) {
                        CalculatorMode.SIMPLE -> SimpleKeypad(
                            onInsert = onInsertToken,
                            onSmartParen = onSmartParen,
                            onToggleSign = onToggleSign,
                            onClearAll = onClearAll,
                            onEvaluate = onEvaluate
                        )
                        CalculatorMode.SCIENTIFIC -> ScientificKeypad(
                            isSecondActive = prefs.isSecondFunctionActive,
                            isHyperbolicActive = prefs.isHyperbolicActive,
                            onToggleSecond = onToggleSecond,
                            onToggleHyperbolic = onToggleHyperbolic,
                            onInsert = onInsertToken,
                            onToggleSign = onToggleSign,
                            onClearAll = onClearAll,
                            onEvaluate = onEvaluate
                        )
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 16.dp)
        )
    }

    if (state.isHistorySheetOpen) {
        HistorySheet(
            entries = state.historyEntries,
            searchQuery = state.historySearchQuery,
            pinnedOnly = state.historyPinnedOnly,
            onSearchQueryChange = onHistorySearchQueryChange,
            onPinnedOnlyChange = onHistoryPinnedOnlyChange,
            onRecallExpression = onRecallHistoryExpression,
            onInsertResult = onInsertHistoryResult,
            onTogglePin = onToggleHistoryPin,
            onSaveMetadata = onSaveHistoryMetadata,
            onDeleteEntry = onDeleteHistoryEntry,
            onClearUnpinned = onClearUnpinnedHistory,
            onDismiss = { onOpenHistorySheet(false) }
        )
    }

    if (state.isMemorySheetOpen) {
        MemorySlotsSheet(
            slots = state.memorySlots,
            currentDisplayValue = state.currentNumericPlainValue,
            onSaveNewSlot = onSaveNamedSlot,
            onInsertSlotValue = onInsertMemorySlot,
            onAdjustSlot = onAdjustMemorySlot,
            onRenameSlot = onRenameMemorySlot,
            onDeleteSlot = onDeleteMemorySlot,
            onDismiss = { onOpenMemorySheet(false) }
        )
    }

    if (state.isSettingsSheetOpen) {
        SettingsSheet(
            preferences = prefs,
            onSelectTheme = onSelectTheme,
            onSelectDarkMode = onSelectDarkMode,
            onSelectPrecision = onSelectPrecision,
            onToggleGrouping = onToggleGrouping,
            onToggleSuperscript = onToggleSuperscript,
            onToggleHaptics = onToggleHaptics,
            onToggleSound = onToggleSound,
            onToggleRestoreSession = onToggleRestoreSession,
            onClearAllData = onClearAllData,
            onDismiss = { onOpenSettingsSheet(false) }
        )
    }
}

@Composable
private fun TopControlBar(
    mode: CalculatorMode,
    angleUnit: com.prismcalc.app.domain.model.AngleUnit,
    pinnedCount: Int,
    onSelectMode: (CalculatorMode) -> Unit,
    onCycleAngleUnit: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenSettings: () -> Unit,
    showModeSwitcher: Boolean
) {
    val colors = PrismTheme.colors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp)
            .pointerInput(showModeSwitcher) {
                if (!showModeSwitcher) return@pointerInput
                var totalDrag = 0f
                detectHorizontalDragGestures(
                    onDragStart = { totalDrag = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        totalDrag += dragAmount
                    },
                    onDragEnd = {
                        when {
                            totalDrag > 56f -> onSelectMode(CalculatorMode.SCIENTIFIC)
                            totalDrag < -56f -> onSelectMode(CalculatorMode.SIMPLE)
                        }
                    }
                )
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.weight(1f)
        ) {
            PrismBrandMark(size = 28.dp, animated = true)
            if (showModeSwitcher) {
                ModeSwitcherPill(
                    currentMode = mode,
                    onModeSelected = onSelectMode,
                    modifier = Modifier.width(164.dp)
                )
            }

            AnimatedVisibility(visible = mode == CalculatorMode.SCIENTIFIC || !showModeSwitcher) {
                AngleUnitChip(
                    angleUnit = angleUnit,
                    onClick = onCycleAngleUnit
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            IconButton(
                onClick = onOpenHistory,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                BadgedBox(
                    badge = {
                        if (pinnedCount > 0) {
                            Badge(
                                containerColor = colors.accentGlow,
                                contentColor = colors.equalsContent
                            ) {
                                Text(pinnedCount.coerceAtMost(99).toString())
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = "History",
                        tint = colors.keyUtilityContent
                    )
                }
            }

            IconButton(
                onClick = onOpenSettings,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Palette,
                    contentDescription = "Themes and Settings",
                    tint = colors.keyUtilityContent
                )
            }
        }
    }
}
