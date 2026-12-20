package com.prismcalc.app.presentation.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.presentation.theme.PrismTheme
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun PrismBrandMark(
    modifier: Modifier = Modifier,
    size: Dp = 32.dp,
    animated: Boolean = true
) {
    val colors = PrismTheme.colors
    val infinite = rememberInfiniteTransition(label = "prismMark")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "prismPhase"
    )
    val t = if (animated) phase else 0.7f

    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val topY = h * 0.10f
        val bottomY = h * 0.88f
        val leftX = w * 0.08f
        val rightX = w * 0.92f

        val shimmerX = cx + cos(t) * w * 0.24f
        val shimmerY = h * 0.45f + sin(t) * h * 0.12f

        // Subtle ambient aura behind prism
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.accentGlow.copy(alpha = if (colors.isDark) 0.42f else 0.26f),
                    colors.equalsGradientEnd.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(shimmerX, shimmerY),
                radius = w * 0.62f
            ),
            radius = w * 0.62f,
            center = Offset(cx, h * 0.56f)
        )

        val outerPath = Path().apply {
            moveTo(cx, topY)
            lineTo(rightX, bottomY)
            lineTo(leftX, bottomY)
            close()
        }

        // Left shadowed glass facet
        val leftFacet = Path().apply {
            moveTo(cx, topY)
            lineTo(cx, bottomY)
            lineTo(leftX, bottomY)
            close()
        }
        drawPath(
            path = leftFacet,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.equalsGradientEnd.copy(alpha = 0.72f),
                    colors.keyOperatorBg.copy(alpha = 0.95f)
                ),
                start = Offset(leftX, topY),
                end = Offset(cx, bottomY)
            )
        )

        // Right illuminated glass facet
        val rightFacet = Path().apply {
            moveTo(cx, topY)
            lineTo(rightX, bottomY)
            lineTo(cx, bottomY)
            close()
        }
        drawPath(
            path = rightFacet,
            brush = Brush.linearGradient(
                colors = listOf(
                    colors.equalsGradientStart.copy(alpha = 0.96f),
                    colors.equalsGradientEnd.copy(alpha = 0.88f),
                    Color(0xFF42DCFF).copy(alpha = 0.82f)
                ),
                start = Offset(cx, topY),
                end = Offset(rightX, bottomY)
            )
        )

        // Crisp specular rim
        drawPath(
            path = outerPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.85f),
                    Color.White.copy(alpha = 0.18f),
                    Color(0xFF6BE8FF).copy(alpha = 0.72f)
                ),
                start = Offset(cx, topY),
                end = Offset(rightX, bottomY)
            ),
            style = Stroke(
                width = (w * 0.036f).coerceAtLeast(1f),
                cap = StrokeCap.Round,
                join = StrokeJoin.Round
            )
        )

        // Center ridge highlight
        drawLine(
            color = Color.White.copy(alpha = 0.35f),
            start = Offset(cx, topY + h * 0.03f),
            end = Offset(cx, bottomY - h * 0.04f),
            strokeWidth = (w * 0.02f).coerceAtLeast(0.75f)
        )

        // Floating precision '=' glyph
        val barW = w * 0.36f
        val barH = h * 0.082f
        val barX = cx - barW / 2f
        val corner = CornerRadius(barH / 2f, barH / 2f)

        drawRoundRect(
            color = Color.White,
            topLeft = Offset(barX, h * 0.50f),
            size = Size(barW, barH),
            cornerRadius = corner
        )
        drawRoundRect(
            brush = Brush.horizontalGradient(
                colors = listOf(Color.White, Color(0xFFC9F4FF))
            ),
            topLeft = Offset(barX, h * 0.63f),
            size = Size(barW, barH),
            cornerRadius = corner
        )
    }
}

@Composable
fun PrismBrandLockup(
    modifier: Modifier = Modifier,
    subtitle: String = "Simple & Scientific · Precision Engine",
    markSize: Dp = 44.dp
) {
    val colors = PrismTheme.colors
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        PrismBrandMark(size = markSize, animated = true)
        Column {
            Text(
                text = "PrismCalc",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                ),
                color = colors.keyNumberContent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.25.sp
                ),
                color = colors.subtleText
            )
        }
    }
}
