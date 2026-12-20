package com.prismcalc.app.presentation.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BookmarkBorder
import androidx.compose.material.icons.rounded.Bookmarks
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.presentation.theme.PrismTheme

@Composable
fun MemoryBar(
    hasMemory: Boolean,
    namedSlotCount: Int,
    onMemoryClear: () -> Unit,
    onMemoryRecall: () -> Unit,
    onMemoryAdd: () -> Unit,
    onMemorySubtract: () -> Unit,
    onMemoryStore: () -> Unit,
    onOpenVault: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PrismTheme.colors

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        MemoryChip(
            label = "MC",
            enabled = hasMemory,
            highlighted = false,
            onClick = onMemoryClear,
            modifier = Modifier.weight(1f)
        )
        MemoryChip(
            label = "MR",
            enabled = hasMemory,
            highlighted = hasMemory,
            onClick = onMemoryRecall,
            modifier = Modifier.weight(1f)
        )
        MemoryChip(
            label = "M+",
            enabled = true,
            highlighted = false,
            onClick = onMemoryAdd,
            modifier = Modifier.weight(1f)
        )
        MemoryChip(
            label = "M−",
            enabled = true,
            highlighted = false,
            onClick = onMemorySubtract,
            modifier = Modifier.weight(1f)
        )
        MemoryChip(
            label = "MS",
            enabled = true,
            highlighted = false,
            onClick = onMemoryStore,
            modifier = Modifier.weight(1f)
        )

        // Vault chip for named memory slots
        val vaultShape = RoundedCornerShape(13.dp)
        val hasSlots = namedSlotCount > 0
        Row(
            modifier = Modifier
                .height(34.dp)
                .clip(vaultShape)
                .background(
                    if (hasSlots) {
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(colors.activeChipBg, colors.keyOperatorBg)
                        )
                    } else {
                        androidx.compose.ui.graphics.Brush.horizontalGradient(
                            listOf(colors.keyScientificBg, colors.keyScientificBg)
                        )
                    }
                )
                .border(
                    0.85.dp,
                    if (hasSlots) colors.accentGlow.copy(alpha = 0.55f) else colors.displayBorder,
                    vaultShape
                )
                .clickable(onClick = onOpenVault)
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (hasSlots) Icons.Rounded.Bookmarks else Icons.Rounded.BookmarkBorder,
                contentDescription = "Memory Vault",
                tint = if (hasSlots) colors.activeChipContent else colors.subtleText,
                modifier = Modifier.size(15.dp)
            )
            if (hasSlots) {
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = namedSlotCount.toString(),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 11.sp,
                        fontFeatureSettings = "tnum"
                    ),
                    color = colors.activeChipContent
                )
            }
        }
    }
}

@Composable
private fun MemoryChip(
    label: String,
    enabled: Boolean,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = PrismTheme.colors
    val shape = RoundedCornerShape(12.dp)
    val bg by animateColorAsState(
        targetValue = when {
            highlighted -> colors.activeChipBg
            enabled -> colors.keyScientificBg
            else -> colors.canvasBackground
        },
        animationSpec = tween(180),
        label = "memChipBg"
    )
    val textColor by animateColorAsState(
        targetValue = when {
            highlighted -> colors.activeChipContent
            enabled -> colors.keyScientificContent
            else -> colors.subtleText.copy(alpha = 0.4f)
        },
        animationSpec = tween(180),
        label = "memChipText"
    )

    Box(
        modifier = modifier
            .height(34.dp)
            .clip(shape)
            .background(bg)
            .border(
                width = 0.6.dp,
                color = if (highlighted) colors.accentGlow.copy(alpha = 0.45f) else colors.displayBorder.copy(alpha = if (enabled) 0.8f else 0.35f),
                shape = shape
            )
            .clickable(enabled = enabled, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 11.5.sp,
                fontWeight = if (highlighted) FontWeight.Bold else FontWeight.SemiBold,
                letterSpacing = 0.3.sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}
