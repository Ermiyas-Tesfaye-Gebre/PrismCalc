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
import com.prismcalc.app.presentation.feedback.KeyFeedbackType

@Composable
fun SimpleKeypad(
    onInsert: (String, KeyFeedbackType) -> Unit,
    onSmartParen: () -> Unit,
    onToggleSign: () -> Unit,
    onClearAll: () -> Unit,
    onEvaluate: () -> Unit,
    modifier: Modifier = Modifier
) {
    val gap = 10.dp

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(gap)
    ) {
        // Row 1
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKeyButton(
                label = "AC",
                style = KeyStyle.CLEAR,
                contentDescriptionText = "Clear all",
                onClick = onClearAll,
                onLongClick = onClearAll,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "( )",
                style = KeyStyle.UTILITY,
                contentDescriptionText = "Parentheses",
                onClick = onSmartParen,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "%",
                style = KeyStyle.UTILITY,
                contentDescriptionText = "Percent",
                onClick = { onInsert("%", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "÷",
                style = KeyStyle.OPERATOR,
                contentDescriptionText = "Divide",
                onClick = { onInsert("÷", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 2
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            DigitKey("7", Modifier.weight(1f).fillMaxHeight(), onInsert)
            DigitKey("8", Modifier.weight(1f).fillMaxHeight(), onInsert)
            DigitKey("9", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = "×",
                style = KeyStyle.OPERATOR,
                contentDescriptionText = "Multiply",
                onClick = { onInsert("×", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 3
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            DigitKey("4", Modifier.weight(1f).fillMaxHeight(), onInsert)
            DigitKey("5", Modifier.weight(1f).fillMaxHeight(), onInsert)
            DigitKey("6", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = "−",
                style = KeyStyle.OPERATOR,
                contentDescriptionText = "Subtract",
                onClick = { onInsert("−", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 4
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            DigitKey("1", Modifier.weight(1f).fillMaxHeight(), onInsert)
            DigitKey("2", Modifier.weight(1f).fillMaxHeight(), onInsert)
            DigitKey("3", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = "+",
                style = KeyStyle.OPERATOR,
                contentDescriptionText = "Add",
                onClick = { onInsert("+", KeyFeedbackType.OPERATOR) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }

        // Row 5
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            horizontalArrangement = Arrangement.spacedBy(gap)
        ) {
            CalculatorKeyButton(
                label = "+/−",
                style = KeyStyle.NUMBER,
                contentDescriptionText = "Toggle sign",
                onClick = onToggleSign,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            DigitKey("0", Modifier.weight(1f).fillMaxHeight(), onInsert)
            CalculatorKeyButton(
                label = ".",
                style = KeyStyle.NUMBER,
                contentDescriptionText = "Decimal point",
                onClick = { onInsert(".", KeyFeedbackType.KEY_TAP) },
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
            CalculatorKeyButton(
                label = "=",
                style = KeyStyle.EQUALS,
                contentDescriptionText = "Equals",
                onClick = onEvaluate,
                modifier = Modifier.weight(1f).fillMaxHeight()
            )
        }
    }
}

@Composable
private fun DigitKey(
    digit: String,
    modifier: Modifier,
    onInsert: (String, KeyFeedbackType) -> Unit
) {
    CalculatorKeyButton(
        label = digit,
        style = KeyStyle.NUMBER,
        contentDescriptionText = digit,
        onClick = { onInsert(digit, KeyFeedbackType.KEY_TAP) },
        modifier = modifier
    )
}
