package com.prismcalc.app.presentation.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.presentation.feedback.KeyFeedbackType

@Composable
fun ScientificKeypad(
    isSecondActive: Boolean,
    isHyperbolicActive: Boolean,
    onToggleSecond: () -> Unit,
    onToggleHyperbolic: () -> Unit,
    onInsert: (String, KeyFeedbackType) -> Unit,
    onToggleSign: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 7.dp

    val sinLabel = when {
        isHyperbolicActive && isSecondActive -> "sinh⁻¹"
        isHyperbolicActive -> "sinh"
        isSecondActive -> "sin⁻¹"
        else -> "sin"
    }
    val cosLabel = when {
        isHyperbolicActive && isSecondActive -> "cosh⁻¹"
        isHyperbolicActive -> "cosh"
        isSecondActive -> "cos⁻¹"
        else -> "cos"
    }
    val tanLabel = when {
        isHyperbolicActive && isSecondActive -> "tanh⁻¹"
        isHyperbolicActive -> "tanh"
        isSecondActive -> "tan⁻¹"
        else -> "tan"
    }
    val lnLabel = if (isSecondActive) "eˣ" else "ln"
    val lnToken = if (isSecondActive) "e^(" else "ln("

    val logLabel = when {
        isHyperbolicActive && isSecondActive -> "2ˣ"
        isSecondActive -> "10ˣ"
        isHyperbolicActive -> "log₂"
        else -> "log"
    }
    val logToken = when {
        isHyperbolicActive && isSecondActive -> "2^("
        isSecondActive -> "10^("
        isHyperbolicActive -> "log₂("
        else -> "log("
    }

    val sqLabel = if (isSecondActive) "x³" else "x²"
    val sqToken = if (isSecondActive) "^3" else "^2"
    val powLabel = if (isSecondActive) "log₂" else "xʸ"
    val powToken = if (isSecondActive) "log₂(" else "^"
    val rootLabel = if (isSecondActive) "∛" else "√"
    val rootToken = if (isSecondActive) "∛(" else "√("
    val factLabel = if (isSecondActive) "|x|" else "x!"
    val factToken = if (isSecondActive) "abs(" else "!"
    val invLabel = if (isSecondActive) "mod" else "1/x"
    val invToken = if (isSecondActive) "mod" else "^(−1)"

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Row 1: Mode toggles & constants
        Row(
            modifier = Modifier.fillMaxWidth().weight(0.88f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKeyButton(
                label = "2nd",
                style = if (isSecondActive) KeyStyle.SCIENTIFIC_ACTIVE else KeyStyle.SCIENTIFIC,
                compact = true,
                onClick = onToggleSecond,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "HYP",
                style = if (isHyperbolicActive) KeyStyle.SCIENTIFIC_ACTIVE else KeyStyle.SCIENTIFIC,
                compact = true,
                onClick = onToggleHyperbolic,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            SciKey("π", "π", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey("e", "e", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey("φ", "φ", Modifier.weight(1f).fillMaxHeight(), onInsert)
        }

        // Row 2: Trig & logarithms
        Row(
            modifier = Modifier.fillMaxWidth().weight(0.92f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            SciKey(sinLabel, "$sinLabel(", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(cosLabel, "$cosLabel(", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(tanLabel, "$tanLabel(", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(lnLabel, lnToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(logLabel, logToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
        }

        // Row 3: Powers, roots, factorial, reciprocal
        Row(
            modifier = Modifier.fillMaxWidth().weight(0.92f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            SciKey(sqLabel, sqToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(powLabel, powToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(rootLabel, rootToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(factLabel, factToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciKey(invLabel, invToken, Modifier.weight(1f).fillMaxHeight(), onInsert)
        }

        // Row 4: Controls & Divide
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKeyButton(
                label = "AC",
                style = KeyStyle.CLEAR,
                compact = true,
                fontSize = 15.sp,
                contentDescriptionText = "Clear all",
                onClick = onClearAll,
                onLongClick = onClearAll,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "(",
                style = KeyStyle.UTILITY,
                compact = true,
                fontSize = 18.sp,
                onClick = { onInsert("(", KeyFeedbackType.KEY_TAP) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = ")",
                style = KeyStyle.UTILITY,
                compact = true,
                fontSize = 18.sp,
                onClick = { onInsert(")", KeyFeedbackType.KEY_TAP) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "%",
                style = KeyStyle.UTILITY,
                compact = true,
                fontSize = 18.sp,
                onClick = { onInsert("%", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "÷",
                style = KeyStyle.OPERATOR,
                compact = true,
                fontSize = 23.sp,
                contentDescriptionText = "Divide",
                onClick = { onInsert("÷", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 5: Ans | 7 | 8 | 9 | ×
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            SciKey("Ans", "Ans", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("7", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("8", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("9", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = "×",
                style = KeyStyle.OPERATOR,
                compact = true,
                fontSize = 23.sp,
                contentDescriptionText = "Multiply",
                onClick = { onInsert("×", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 6: |x| | 4 | 5 | 6 | −
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            SciKey("|x|", "abs(", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("4", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("5", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("6", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = "−",
                style = KeyStyle.OPERATOR,
                compact = true,
                fontSize = 23.sp,
                contentDescriptionText = "Subtract",
                onClick = { onInsert("−", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 7: mod | 1 | 2 | 3 | +
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            SciKey("mod", "mod", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("1", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("2", Modifier.weight(1f).fillMaxHeight(), onInsert)
            SciDigitKey("3", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = "+",
                style = KeyStyle.OPERATOR,
                compact = true,
                fontSize = 23.sp,
                contentDescriptionText = "Add",
                onClick = { onInsert("+", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 8: +/− | 0 (wide) | . | =
        Row(
            modifier = Modifier.fillMaxWidth().weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKeyButton(
                label = "+/−",
                style = KeyStyle.SCIENTIFIC,
                compact = true,
                fontSize = 15.sp,
                contentDescriptionText = "Toggle sign",
                onClick = onToggleSign,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "0",
                style = KeyStyle.NUMBER,
                compact = true,
                fontSize = 22.sp,
                contentDescriptionText = "0",
                onClick = { onInsert("0", KeyFeedbackType.KEY_TAP) },
                modifier = Modifier.weight(2f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = ".",
                style = KeyStyle.NUMBER,
                compact = true,
                fontSize = 22.sp,
                contentDescriptionText = "Decimal point",
                onClick = { onInsert(".", KeyFeedbackType.KEY_TAP) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "=",
                style = KeyStyle.EQUALS,
                compact = true,
                fontSize = 24.sp,
                contentDescriptionText = "Equals",
                onClick = onEvaluate,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun SciKey(
    label: String,
    token: String,
    modifier: Modifier,
    onInsert: (String, KeyFeedbackType) -> Unit
) {
    CalculatorKeyButton(
        label = label,
        style = KeyStyle.SCIENTIFIC,
        compact = true,
        fontSize = when {
            label.length >= 6 -> 11.5.sp
            label.length >= 4 -> 13.sp
            label.length >= 3 -> 14.sp
            else -> 16.sp
        },
        contentDescriptionText = label,
        onClick = { onInsert(token, KeyFeedbackType.OPERATOR) },
        modifier = modifier
    )
}

@Composable
private fun SciDigitKey(
    digit: String,
    modifier: Modifier,
    onInsert: (String, KeyFeedbackType) -> Unit
) {
    CalculatorKeyButton(
        label = digit,
        style = KeyStyle.NUMBER,
        compact = true,
        fontSize = 22.sp,
        contentDescriptionText = digit,
        onClick = { onInsert(digit, KeyFeedbackType.KEY_TAP) },
        modifier = modifier
    )
}
