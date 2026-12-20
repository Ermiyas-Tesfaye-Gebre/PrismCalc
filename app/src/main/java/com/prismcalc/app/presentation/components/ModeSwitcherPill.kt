package com.prismcalc.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.presentation.theme.PrismTheme

@Composable
fun ModeSwitcherPill(
    currentMode: CalculatorMode,
    onModeSelected: (CalculatorMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PrismTheme.colors
    val containerShape = CircleShape

    BoxWithConstraints(
        modifier = modifier
            .height(40.dp)
            .clip(containerShape)
            .background(colors.displayCardSurface.copy(alpha = 0.92f))
            .border(
                width = 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        if (colors.isDark) Color.White.copy(alpha = 0.16f) else Color.White,
                        colors.displayBorder
                    )
                ),
                shape = containerShape
            )
            .padding(3.5.dp)
    ) {
        val segmentWidth = maxWidth / 2
        val indicatorOffset by animateDpAsState(
            targetValue = if (currentMode == CalculatorMode.SIMPLE) 0.dp else segmentWidth,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "modeIndicatorOffset"
        )

        Box(
            modifier = Modifier
                .offset(x = indicatorOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(
                    elevation = 4.dp,
                    shape = containerShape,
                    ambientColor = colors.accentGlow.copy(alpha = 0.35f),
                    spotColor = colors.accentGlow.copy(alpha = 0.35f)
                )
                .clip(containerShape)
                .background(
                    brush = Brush.linearGradient(
                        colors = listOf(
                            colors.equalsGradientStart,
                            colors.equalsGradientEnd
                        )
                    )
                )
                .border(
                    width = 0.6.dp,
                    color = Color.White.copy(alpha = 0.28f),
                    shape = containerShape
                )
        )

        Row(modifier = Modifier.fillMaxSize()) {
            CalculatorMode.entries.forEach { mode ->
                val isSelected = mode == currentMode
                val textColor by animateColorAsState(
                    targetValue = if (isSelected) colors.equalsContent else colors.subtleText,
                    animationSpec = tween(180),
                    label = "modeTextColor"
                )
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .clip(containerShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) { onModeSelected(mode) },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 12.sp,
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                            letterSpacing = 0.2.sp
                        ),
                        color = textColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun AngleUnitChip(
    angleUnit: AngleUnit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PrismTheme.colors
    Box(
        modifier = modifier
            .height(34.dp)
            .clip(CircleShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        colors.keyOperatorBg,
                        colors.activeChipBg
                    )
                )
            )
            .border(
                width = 0.85.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.accentGlow.copy(alpha = 0.58f),
                        colors.equalsGradientEnd.copy(alpha = 0.28f)
                    )
                ),
                shape = CircleShape
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = angleUnit.shortLabel,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.sp,
                letterSpacing = 0.9.sp,
                fontWeight = FontWeight.Bold
            ),
            color = colors.keyOperatorContent
        )
    }
}
