package com.prismcalc.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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
        targetValue = if (isPressed) 0.90f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "keyScale"
    )

    val sheenAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.22f else 0.0f,
        animationSpec = tween(durationMillis = 120),
        label = "keySheen"
    )

    val baseRadius: Dp = if (compact) 17.dp else 24.dp
    val pressedRadius: Dp = if (compact) 11.dp else 15.dp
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

    // Subtle specular glass rim simulating overhead studio light
    val borderBrush = when (style) {
        KeyStyle.EQUALS -> Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.48f),
                Color.White.copy(alpha = 0.08f)
            )
        )
        KeyStyle.SCIENTIFIC_ACTIVE -> Brush.linearGradient(
            colors = listOf(
                colors.accentGlow.copy(alpha = 0.8f),
                colors.equalsGradientEnd.copy(alpha = 0.45f)
            )
        )
        KeyStyle.OPERATOR -> Brush.linearGradient(
            colors = listOf(
                colors.accentGlow.copy(alpha = if (colors.isDark) 0.40f else 0.25f),
                colors.displayBorder.copy(alpha = 0.15f)
            )
        )
        KeyStyle.NUMBER -> Brush.linearGradient(
            colors = listOf(
                if (colors.isDark) Color.White.copy(alpha = 0.12f) else Color.White.copy(alpha = 0.9f),
                colors.keyNumberBorder.copy(alpha = if (colors.isDark) 0.55f else 0.85f)
            )
        )
        KeyStyle.CLEAR -> Brush.linearGradient(
            colors = listOf(
                colors.keyClearContent.copy(alpha = 0.34f),
                Color.Transparent
            )
        )
        else -> Brush.linearGradient(
            colors = listOf(
                if (colors.isDark) Color.White.copy(alpha = 0.09f) else Color.White.copy(alpha = 0.7f),
                colors.displayBorder.copy(alpha = 0.4f)
            )
        )
    }

    val borderWidth = if (style == KeyStyle.SCIENTIFIC_ACTIVE || style == KeyStyle.EQUALS) 1.dp else 0.85.dp

    val resolvedFontSize = fontSize ?: when {
        compact && label.length >= 4 -> 13.sp
        compact && label.length >= 2 -> 15.sp
        compact -> 18.sp
        style == KeyStyle.NUMBER -> 27.sp
        style == KeyStyle.OPERATOR || style == KeyStyle.EQUALS -> 29.sp
        label.length >= 2 -> 19.sp
        else -> 22.sp
    }

    val resolvedWeight = when (style) {
        KeyStyle.NUMBER -> FontWeight.Medium
        KeyStyle.OPERATOR, KeyStyle.EQUALS -> FontWeight.SemiBold
        KeyStyle.SCIENTIFIC_ACTIVE -> FontWeight.Bold
        else -> FontWeight.Medium
    }

    // Multi-stop vertical lighting gradient gives every key tactile faceted depth
    val bgBrush = when (style) {
        KeyStyle.EQUALS -> Brush.linearGradient(
            colors = listOf(
                colors.equalsGradientStart,
                colors.equalsGradientEnd,
                colors.accentGlow
            ),
            start = Offset.Zero,
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
        KeyStyle.NUMBER -> Brush.verticalGradient(
            colors = listOf(
                if (colors.isDark) Color.White.copy(alpha = 0.045f) else Color.White,
                Color.Transparent
            )
        )
        else -> Brush.verticalGradient(
            colors = listOf(
                if (colors.isDark) Color.White.copy(alpha = 0.06f) else Color.White.copy(alpha = 0.42f),
                Color.Transparent
            )
        )
    }

    val elevationModifier = when {
        style == KeyStyle.EQUALS -> Modifier.shadow(
            elevation = if (isPressed) 3.dp else 12.dp,
            shape = shape,
            ambientColor = colors.accentGlow.copy(alpha = 0.48f),
            spotColor = colors.equalsGradientEnd.copy(alpha = 0.56f)
        )
        style == KeyStyle.NUMBER && !colors.isDark -> Modifier.shadow(
            elevation = if (isPressed) 0.dp else 2.dp,
            shape = shape,
            ambientColor = Color.Black.copy(alpha = 0.08f),
            spotColor = Color.Black.copy(alpha = 0.08f)
        )
        else -> Modifier
    }

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .then(elevationModifier)
            .clip(shape)
            .background(color = if (style == KeyStyle.EQUALS) colors.equalsGradientStart else animatedBg, shape = shape)
            .background(brush = bgBrush, shape = shape)
            .border(width = borderWidth, brush = borderBrush, shape = shape)
            .drawWithContent {
                drawContent()
                if (sheenAlpha > 0f) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                (if (style == KeyStyle.EQUALS) Color.White else colors.accentGlow).copy(alpha = sheenAlpha),
                                Color.Transparent
                            ),
                            center = Offset(size.width / 2f, size.height * 0.35f),
                            radius = size.maxDimension * 0.72f
                        )
                    )
                }
            }
            .semantics { contentDescription = contentDescriptionText }
            .combinedClickable(
                interactionSource = interactionSource,
                indication = ripple(
                    bounded = true,
                    color = if (style == KeyStyle.EQUALS) Color.White.copy(alpha = 0.32f) else colors.accentGlow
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
