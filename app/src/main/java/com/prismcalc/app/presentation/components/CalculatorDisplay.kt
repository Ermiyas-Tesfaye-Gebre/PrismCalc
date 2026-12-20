package com.prismcalc.app.presentation.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.automirrored.rounded.Redo
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.presentation.theme.PrismTheme
import kotlin.math.abs

@Composable
fun CalculatorDisplay(
    rawExpression: String,
    rawCursor: Int,
    unclosedParensCount: Int,
    previewText: String,
    isError: Boolean,
    justEvaluated: Boolean,
    activeMemoryLabel: String?,
    lastAnswerPreview: String?,
    canUndo: Boolean,
    canRedo: Boolean,
    useGrouping: Boolean,
    onCursorChange: (Int) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onBackspace: () -> Unit,
    onBackspaceLongPress: () -> Unit,
    onCopyResult: () -> Unit,
    onInsertAnswer: () -> Unit,
    onPullHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PrismTheme.colors
    val cardShape = RoundedCornerShape(30.dp)

    val mapping = remember(rawExpression, useGrouping) {
        buildExpressionDisplayMapping(rawExpression, useGrouping)
    }
    val displayCursor = mapping.rawToDisplay[rawCursor.coerceIn(0, rawExpression.length)]

    val exprScrollState = rememberScrollState()
    var textLayoutResult by remember { mutableStateOf<TextLayoutResult?>(null) }

    // Scroll to keep cursor visible whenever cursor or text changes
    LaunchedEffect(displayCursor, mapping.displayText) {
        val layout = textLayoutResult
        if (layout != null) {
            val safeIdx = displayCursor.coerceIn(0, mapping.displayText.length)
            val caretRect = layout.getCursorRect(safeIdx)
            val targetScroll = (caretRect.right - 220f).toInt().coerceAtLeast(0)
            if (safeIdx == mapping.displayText.length) {
                exprScrollState.animateScrollTo(exprScrollState.maxValue)
            } else if (abs(exprScrollState.value - targetScroll) > 120) {
                exprScrollState.animateScrollTo(targetScroll)
            }
        } else {
            exprScrollState.scrollTo(exprScrollState.maxValue)
        }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "caretBlink")
    val caretAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 540, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "caretAlpha"
    )

    val exprFontSize = when {
        mapping.displayText.length <= 10 -> 46.sp
        mapping.displayText.length <= 15 -> 38.sp
        mapping.displayText.length <= 22 -> 31.sp
        else -> 25.sp
    }

    val ghostSuffix = if (unclosedParensCount > 0) ")".repeat(unclosedParensCount) else ""

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        colors.displayCardSurface.copy(alpha = if (colors.isDark) 0.94f else 0.98f),
                        colors.canvasBackground.copy(alpha = if (colors.isDark) 0.96f else 0.90f)
                    )
                )
            )
            .drawBehind {
                // Subtle prismatic refraction glow tucked in the upper-right glass corner
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            colors.accentGlow.copy(alpha = if (colors.isDark) 0.16f else 0.10f),
                            colors.equalsGradientEnd.copy(alpha = if (colors.isDark) 0.06f else 0.03f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.85f, size.height * 0.12f),
                        radius = size.maxDimension * 0.72f
                    ),
                    radius = size.maxDimension * 0.72f,
                    center = Offset(size.width * 0.85f, size.height * 0.12f)
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF42DCFF).copy(alpha = if (colors.isDark) 0.07f else 0.04f),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.12f, size.height * 0.88f),
                        radius = size.maxDimension * 0.55f
                    ),
                    radius = size.maxDimension * 0.55f,
                    center = Offset(size.width * 0.12f, size.height * 0.88f)
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        if (colors.isDark) Color.White.copy(alpha = 0.18f) else Color.White,
                        colors.displayBorder,
                        colors.accentGlow.copy(alpha = if (colors.isDark) 0.30f else 0.18f)
                    )
                ),
                shape = cardShape
            )
            .pointerInput(Unit) {
                var accumulatedDrag = 0f
                detectVerticalDragGestures(
                    onDragStart = { accumulatedDrag = 0f },
                    onVerticalDrag = { _, dragAmount ->
                        accumulatedDrag += dragAmount
                        if (accumulatedDrag > 68f) {
                            accumulatedDrag = 0f
                            onPullHistory()
                        }
                    }
                )
            }
            .padding(start = 18.dp, end = 12.dp, top = 10.dp, bottom = 8.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        // Top status chips: M badge, Ans chip, Undo/Redo
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                AnimatedVisibility(visible = activeMemoryLabel != null) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.activeChipBg)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "M $activeMemoryLabel",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.activeChipContent,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                AnimatedVisibility(visible = !lastAnswerPreview.isNullOrEmpty()) {
                    Box(
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(colors.keyScientificBg)
                            .border(0.6.dp, colors.displayBorder, CircleShape)
                            .clickable(onClick = onInsertAnswer)
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Ans $lastAnswerPreview",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontFeatureSettings = "tnum"
                            ),
                            color = colors.subtleText,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onUndo,
                    enabled = canUndo,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Undo,
                        contentDescription = "Undo",
                        tint = if (canUndo) colors.keyScientificContent else colors.subtleText.copy(alpha = 0.28f),
                        modifier = Modifier.size(18.dp)
                    )
                }
                IconButton(
                    onClick = onRedo,
                    enabled = canRedo,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Redo,
                        contentDescription = "Redo",
                        tint = if (canRedo) colors.keyScientificContent else colors.subtleText.copy(alpha = 0.28f),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Main interactive expression area with tap-to-place cursor and ghost auto-close parens
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .horizontalScroll(exprScrollState),
            contentAlignment = Alignment.CenterEnd
        ) {
            if (mapping.displayText.isEmpty()) {
                Text(
                    text = "0",
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = 48.sp,
                        fontWeight = FontWeight.Light,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.subtleText.copy(alpha = 0.42f),
                    maxLines = 1,
                    modifier = Modifier.padding(end = 6.dp)
                )
            } else {
                val annotated = remember(mapping.displayText, ghostSuffix, colors.keyOperatorContent, colors.subtleText) {
                    buildAnnotatedString {
                        mapping.displayText.forEach { ch ->
                            if (ch in setOf('+', '−', '×', '÷', '^', '%')) {
                                withStyle(SpanStyle(color = colors.keyOperatorContent)) {
                                    append(ch)
                                }
                            } else {
                                append(ch)
                            }
                        }
                        if (ghostSuffix.isNotEmpty()) {
                            withStyle(SpanStyle(color = colors.subtleText.copy(alpha = 0.35f))) {
                                append(ghostSuffix)
                            }
                        }
                    }
                }

                Text(
                    text = annotated,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontSize = exprFontSize,
                        lineHeight = exprFontSize * 1.15f,
                        fontWeight = if (justEvaluated) FontWeight.Normal else FontWeight.Light,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.keyNumberContent,
                    maxLines = 1,
                    softWrap = false,
                    onTextLayout = { textLayoutResult = it },
                    modifier = Modifier
                        .padding(horizontal = 4.dp)
                        .pointerInput(mapping.displayText) {
                            detectTapGestures { tapOffset ->
                                val layout = textLayoutResult ?: return@detectTapGestures
                                val tappedDisplayIdx = layout
                                    .getOffsetForPosition(tapOffset)
                                    .coerceIn(0, mapping.displayText.length)
                                val mappedRaw = mapping.displayToRaw(tappedDisplayIdx)
                                onCursorChange(mappedRaw)
                            }
                        }
                        .drawWithContent {
                            drawContent()
                            val layout = textLayoutResult
                            if (layout != null && !justEvaluated) {
                                val safeIdx = displayCursor.coerceIn(0, mapping.displayText.length)
                                val caretRect = layout.getCursorRect(safeIdx)
                                val widthPx = 2.5.dp.toPx()
                                val insetTop = caretRect.height * 0.14f
                                drawRect(
                                    color = colors.accentGlow.copy(alpha = caretAlpha),
                                    topLeft = Offset(caretRect.left - widthPx / 2f, caretRect.top + insetTop),
                                    size = Size(widthPx, caretRect.height - insetTop * 2f)
                                )
                            }
                        }
                )
            }
        }

        Spacer(modifier = Modifier.height(6.dp))

        // Bottom row: live preview / error + Copy + Backspace
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            AnimatedContent(
                targetState = previewText to isError,
                transitionSpec = { fadeIn(tween(140)) togetherWith fadeOut(tween(100)) },
                label = "previewTransition",
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable(enabled = previewText.isNotEmpty() && !isError, onClick = onCopyResult)
                    .padding(vertical = 2.dp, horizontal = 2.dp)
            ) { (text, error) ->
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (text.isEmpty()) " " else text,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontSize = if (error) 16.sp else 23.sp,
                            fontWeight = if (error) FontWeight.Medium else FontWeight.SemiBold,
                            fontFeatureSettings = "tnum"
                        ),
                        color = when {
                            error -> colors.errorText
                            justEvaluated -> colors.keyOperatorContent
                            else -> colors.subtleText
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (text.isNotEmpty() && !error) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = "Copy result",
                            tint = colors.subtleText.copy(alpha = 0.55f),
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            // Backspace pill (tap deletes 1 token, long-press clears all)
            Box(
                modifier = Modifier
                    .size(width = 44.dp, height = 36.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { onBackspace() },
                            onLongPress = { onBackspaceLongPress() }
                        )
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.Backspace,
                    contentDescription = "Delete",
                    tint = if (rawExpression.isNotEmpty()) colors.keyOperatorContent else colors.subtleText.copy(alpha = 0.35f),
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // Subtle drag handle indicating swipe-down opens History
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .width(34.dp)
                    .height(3.5.dp)
                    .clip(CircleShape)
                    .background(colors.displayBorder)
                    .clickable(onClick = onPullHistory)
            )
        }
    }
}

private data class ExpressionDisplayMapping(
    val displayText: String,
    val rawToDisplay: IntArray
) {
    fun displayToRaw(displayOffset: Int): Int {
        var count = 0
        val limit = displayOffset.coerceIn(0, displayText.length)
        for (i in 0 until limit) {
            if (displayText[i] != ',') count++
        }
        return count.coerceIn(0, rawToDisplay.lastIndex)
    }
}

private fun buildExpressionDisplayMapping(
    raw: String,
    useGrouping: Boolean
): ExpressionDisplayMapping {
    val rawToDisplay = IntArray(raw.length + 1)
    if (!useGrouping || raw.isEmpty()) {
        for (i in raw.indices) rawToDisplay[i] = i
        rawToDisplay[raw.length] = raw.length
        return ExpressionDisplayMapping(raw, rawToDisplay)
    }

    val sb = StringBuilder(raw.length + 8)
    var i = 0
    while (i < raw.length) {
        val ch = raw[i]
        if (ch.isDigit()) {
            val start = i
            while (i < raw.length && raw[i].isDigit()) i++
            val isAfterDecimal = start > 0 && raw[start - 1] == '.'
            val isInExponent = start > 0 && (
                raw[start - 1] == 'E' ||
                    ((raw[start - 1] == '-' || raw[start - 1] == '+' || raw[start - 1] == '−') &&
                        start > 1 && raw[start - 2] == 'E')
                )
            val len = i - start
            for (k in 0 until len) {
                rawToDisplay[start + k] = sb.length
                sb.append(raw[start + k])
                val remaining = len - k - 1
                if (!isAfterDecimal && !isInExponent && len > 3 && remaining > 0 && remaining % 3 == 0) {
                    sb.append(',')
                }
            }
        } else {
            rawToDisplay[i] = sb.length
            sb.append(ch)
            i++
        }
    }
    rawToDisplay[raw.length] = sb.length
    return ExpressionDisplayMapping(sb.toString(), rawToDisplay)
}
