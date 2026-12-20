package com.prismcalc.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.presentation.theme.PrismTheme

enum class KeyStyle {
    NUMBER,
    UTILITY,
    OPERATOR,
    SCIENTIFIC,
    SCIENTIFIC_ACTIVE,
    CLEAR,
    EQUALS
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CalculatorKeyButton(
    label: String,
    style: KeyStyle,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    subLabel: String? = null,
    icon: ImageVector? = null,
    contentDescriptionText: String = label,
    fontSize: TextUnit? = null,
    compact: Boolean = false,
    onLongClick: (() -> Unit)? = null
) {
    val colors = PrismTheme.colors
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.92f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "keyScale"
    )

    val baseRadius: Dp = if (compact) 16.dp else 22.dp
    val pressedRadius: Dp = if (compact) 11.dp else 14.dp
    val cornerRadius by animateDpAsState(
        targetValue = if (isPressed) pressedRadius else baseRadius,
        animationSpec = spring(stiffness = Spring.StiffnessHigh),
        label = "keyRadius"
    )

    val shape = RoundedCornerShape(cornerRadius)

    val targetBg = when (style) {
        KeyStyle.NUMBER -> colors.keyNumberBg
        KeyStyle.UTILITY -> colors.keyUtilityBg
        KeyStyle.OPERATOR -> colors.keyOperatorBg
        KeyStyle.SCIENTIFIC -> colors.keyScientificBg
        KeyStyle.SCIENTIFIC_ACTIVE -> colors.activeChipBg
        KeyStyle.CLEAR -> colors.keyClearBg
        KeyStyle.EQUALS -> colors.equalsGradientStart
    }
    val targetContent = when (style) {
        KeyStyle.NUMBER -> colors.keyNumberContent
        KeyStyle.UTILITY -> colors.keyUtilityContent
        KeyStyle.OPERATOR -> colors.keyOperatorContent
        KeyStyle.SCIENTIFIC -> colors.keyScientificContent
        KeyStyle.SCIENTIFIC_ACTIVE -> colors.activeChipContent
        KeyStyle.CLEAR -> colors.keyClearContent
        KeyStyle.EQUALS -> colors.equalsContent
    }

    val animatedBg by animateColorAsState(targetBg, tween(180), label = "keyBg")
    val animatedContent by animateColorAsState(targetContent, tween(180), label = "keyContent")

    val borderStroke = when (style) {
        KeyStyle.NUMBER -> BorderStroke(0.75.dp, colors.keyNumberBorder)
        KeyStyle.SCIENTIFIC_ACTIVE -> BorderStroke(1.dp, colors.accentGlow.copy(alpha = 0.55f))
        KeyStyle.SCIENTIFIC -> BorderStroke(0.5.dp, colors.displayBorder.copy(alpha = 0.6f))
        else -> null
    }

    val resolvedFontSize = fontSize ?: when {
        compact && label.length >= 4 -> 13.sp
        compact && label.length >= 2 -> 15.sp
        compact -> 18.sp
        style == KeyStyle.NUMBER -> 26.sp
        style == KeyStyle.OPERATOR || style == KeyStyle.EQUALS -> 28.sp
        label.length >= 2 -> 19.sp
        else -> 22.sp
    }

    val resolvedWeight = when (style) {
        KeyStyle.NUMBER -> FontWeight.Medium
        KeyStyle.OPERATOR, KeyStyle.EQUALS -> FontWeight.SemiBold
        KeyStyle.SCIENTIFIC_ACTIVE -> FontWeight.Bold
        else -> FontWeight.Medium
    }

    val bgModifier = if (style == KeyStyle.EQUALS) {
        Modifier.background(
            brush = Brush.linearGradient(
                colors = listOf(colors.equalsGradientStart, colors.equalsGradientEnd)
            ),
            shape = shape
        )
    } else {
        Modifier.background(color = animatedBg, shape = shape)
    }

    val elevationModifier = if (style == KeyStyle.EQUALS) {
        Modifier.shadow(
            elevation = if (isPressed) 2.dp else 8.dp,
            shape = shape,
            ambientColor = colors.accentGlow.copy(alpha = 0.35f),
            spotColor = colors.accentGlow.copy(alpha = 0.45f)
        )
    } else {
        Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(elevationModifier)
            .clip(shape)
            .then(bgModifier)
            .then(
                if (borderStroke != null) Modifier.border(borderStroke, shape) else Modifier
            )
            .semantics { contentDescription = contentDescriptionText }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = if (style == KeyStyle.EQUALS) Color.White.copy(alpha = 0.25f) else colors.accentGlow
                ),
                role = Role.Button,
                onClick = onClick,
                onLongClick = onLongClick
            ),
        contentAlignment = Alignment.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = animatedContent,
                modifier = Modifier.padding(if (compact) 6.dp else 10.dp)
            )
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                if (subLabel != null && !compact) {
                    Text(
                        text = subLabel,
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 9.sp),
                        color = animatedContent.copy(alpha = 0.55f),
                        maxLines = 1,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 6.dp, end = 8.dp)
                    )
                }
                Text(
                    text = label,
                    fontSize = resolvedFontSize,
                    fontWeight = resolvedWeight,
                    color = animatedContent,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFeatureSettings = "tnum"
                    ),
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        }
    }
}
