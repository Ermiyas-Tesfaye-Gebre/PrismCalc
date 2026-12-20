package com.prismcalc.app.presentation.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.DarkModePreference
import com.prismcalc.app.domain.model.UserPreferences
import com.prismcalc.app.presentation.theme.PrismTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsSheet(
    preferences: UserPreferences,
    onSelectTheme: (AppThemeStyle) -> Unit,
    onSelectDarkMode: (DarkModePreference) -> Unit,
    onSelectPrecision: (Int) -> Unit,
    onToggleGrouping: (Boolean) -> Unit,
    onToggleSuperscript: (Boolean) -> Unit,
    onToggleHaptics: (Boolean) -> Unit,
    onToggleSound: (Boolean) -> Unit,
    onToggleRestoreSession: (Boolean) -> Unit,
    onClearAllData: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = PrismTheme.colors
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = colors.displayCardSurface,
        contentColor = colors.keyNumberContent
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp)
        ) {
            PrismBrandLockup(
                subtitle = "Version 1.0 · Simple & Scientific",
                markSize = 42.dp
            )

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Theme Palette")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                AppThemeStyle.entries.forEach { style ->
                    ThemeSwatchCard(
                        style = style,
                        isSelected = style == preferences.themeStyle,
                        isDark = colors.isDark,
                        onClick = { onSelectTheme(style) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Brightness Mode")
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                DarkModePreference.entries.forEach { mode ->
                    FilterChip(
                        selected = mode == preferences.darkMode,
                        onClick = { onSelectDarkMode(mode) },
                        label = {
                            Text(
                                text = mode.displayName,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.activeChipBg,
                            selectedLabelColor = colors.activeChipContent
                        ),
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            SectionHeader("Decimal Precision")
            Spacer(modifier = Modifier.height(8.dp))

            val precisionOptions = listOf(
                UserPreferences.PRECISION_AUTO to "Auto",
                2 to "2",
                4 to "4",
                6 to "6",
                8 to "8",
                10 to "10"
            )
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                precisionOptions.forEach { (value, label) ->
                    FilterChip(
                        selected = preferences.decimalPrecision == value,
                        onClick = { onSelectPrecision(value) },
                        label = { Text(label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.activeChipBg,
                            selectedLabelColor = colors.activeChipContent
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colors.dividerColor)
            Spacer(modifier = Modifier.height(6.dp))

            SettingSwitchRow(
                title = "Thousands grouping",
                subtitle = "Format numbers like 1,234,567.89",
                checked = preferences.useGroupingSeparator,
                onCheckedChange = onToggleGrouping
            )
            SettingSwitchRow(
                title = "Superscript exponents",
                subtitle = "Display 1.2×10⁸ instead of 1.2E+8",
                checked = preferences.useScientificSuperscript,
                onCheckedChange = onToggleSuperscript
            )
            SettingSwitchRow(
                title = "Haptic feedback",
                subtitle = "Tactile vibration on every keypress",
                checked = preferences.hapticsEnabled,
                onCheckedChange = onToggleHaptics
            )
            SettingSwitchRow(
                title = "Key click sound",
                subtitle = "Subtle audio feedback when tapping",
                checked = preferences.soundEnabled,
                onCheckedChange = onToggleSound
            )
            SettingSwitchRow(
                title = "Restore last session",
                subtitle = "Reopen with your previous expression & state",
                checked = preferences.restoreLastSession,
                onCheckedChange = onToggleRestoreSession
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = colors.dividerColor)
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Clear saved memory & history",
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.keyNumberContent
                    )
                    Text(
                        text = "Removes all history entries and vault slots",
                        style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                        color = colors.subtleText
                    )
                }
                TextButton(onClick = onClearAllData) {
                    Text(
                        text = "Clear",
                        color = colors.errorText,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

@Composable
private fun SectionHeader(title: String) {
    Text(
        text = title.uppercase(),
        style = MaterialTheme.typography.labelMedium.copy(
            letterSpacing = 1.sp,
            fontWeight = FontWeight.Bold
        ),
        color = PrismTheme.colors.subtleText
    )
}

@Composable
private fun ThemeSwatchCard(
    style: AppThemeStyle,
    isSelected: Boolean,
    isDark: Boolean,
    onClick: () -> Unit
) {
    val colors = PrismTheme.colors
    val shape = RoundedCornerShape(18.dp)
    val previewSurface = Color(if (isDark) style.previewSurfaceDarkHex else style.previewSurfaceLightHex)
    val previewAccent = Color(style.previewAccentHex)

    Column(
        modifier = Modifier
            .width(104.dp)
            .clip(shape)
            .background(if (isSelected) colors.activeChipBg else colors.keyNumberBg)
            .border(
                width = if (isSelected) 1.5.dp else 0.75.dp,
                color = if (isSelected) colors.accentGlow else colors.displayBorder,
                shape = shape
            )
            .clickable(onClick = onClick)
            .padding(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(previewSurface, previewSurface.copy(alpha = 0.88f))
                    )
                )
                .border(0.75.dp, previewAccent.copy(alpha = 0.35f), RoundedCornerShape(13.dp))
                .padding(horizontal = 8.dp, vertical = 6.dp)
        ) {
            // Mini display + glowing '=' key mockup
            Column(
                modifier = Modifier.align(Alignment.CenterStart),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(if (isDark) Color.White.copy(alpha = 0.55f) else Color.Black.copy(alpha = 0.45f))
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(if (isDark) Color.White.copy(alpha = 0.14f) else Color.Black.copy(alpha = 0.08f))
                    )
                    Box(
                        modifier = Modifier
                            .size(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(previewAccent.copy(alpha = 0.35f))
                    )
                    Box(
                        modifier = Modifier
                            .width(20.dp)
                            .height(12.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(previewAccent)
                    )
                }
            }
            if (isSelected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(15.dp)
                        .clip(CircleShape)
                        .background(previewAccent),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Check,
                        contentDescription = "Selected",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = style.displayName,
            style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
            color = if (isSelected) colors.activeChipContent else colors.keyNumberContent,
            maxLines = 1
        )
    }
}

@Composable
private fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    val colors = PrismTheme.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = colors.keyNumberContent
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = colors.subtleText
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
