package com.prismcalc.app.presentation.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.DarkModePreference

private val LocalPrismExtendedColors = staticCompositionLocalOf { ObsidianDarkColors }

object PrismTheme {
    val colors: PrismExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalPrismExtendedColors.current
}

@Composable
fun PrismCalcTheme(
    themeStyle: AppThemeStyle,
    darkModePreference: DarkModePreference,
    content: @Composable () -> Unit
) {
    val isDark = when (darkModePreference) {
        DarkModePreference.SYSTEM -> isSystemInDarkTheme()
        DarkModePreference.LIGHT -> false
        DarkModePreference.DARK -> true
    }

    val context = LocalContext.current
    val useDynamic = themeStyle == AppThemeStyle.DYNAMIC_YOU && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

    val dynamicScheme = if (useDynamic) {
        if (isDark) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    } else null

    val targetExtended = when {
        dynamicScheme != null -> dynamicScheme.toExtendedColors(isDark)
        themeStyle == AppThemeStyle.DAYLIGHT -> if (isDark) EditorialDarkColors else EditorialLightColors
        themeStyle == AppThemeStyle.SOLAR_AMBER -> if (isDark) SolarDarkColors else SolarLightColors
        themeStyle == AppThemeStyle.EMERALD_MINT -> if (isDark) EmeraldDarkColors else EmeraldLightColors
        else -> if (isDark) ObsidianDarkColors else ObsidianLightColors
    }

    val animatedExtended = animateExtendedColors(targetExtended)
    val colorScheme = dynamicScheme ?: animatedExtended.toMaterialColorScheme()

    CompositionLocalProvider(LocalPrismExtendedColors provides animatedExtended) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = PrismTypography,
            content = content
        )
    }
}

private fun ColorScheme.toExtendedColors(isDark: Boolean): PrismExtendedColors =
    PrismExtendedColors(
        canvasBackground = background,
        displayCardSurface = surfaceContainerLow,
        displayBorder = outlineVariant,
        keyNumberBg = surfaceContainer,
        keyNumberContent = onSurface,
        keyNumberBorder = outlineVariant.copy(alpha = 0.5f),
        keyUtilityBg = surfaceContainerHighest,
        keyUtilityContent = onSurface,
        keyOperatorBg = primaryContainer,
        keyOperatorContent = onPrimaryContainer,
        keyScientificBg = surfaceContainerLow,
        keyScientificContent = onSurfaceVariant,
        keyClearBg = errorContainer,
        keyClearContent = onErrorContainer,
        equalsGradientStart = primary,
        equalsGradientEnd = tertiary,
        equalsContent = onPrimary,
        activeChipBg = secondaryContainer,
        activeChipContent = onSecondaryContainer,
        accentGlow = primary,
        errorText = error,
        subtleText = onSurfaceVariant,
        dividerColor = outlineVariant,
        isDark = isDark
    )

private fun PrismExtendedColors.toMaterialColorScheme(): ColorScheme = if (isDark) {
    darkColorScheme(
        primary = equalsGradientStart,
        onPrimary = equalsContent,
        primaryContainer = keyOperatorBg,
        onPrimaryContainer = keyOperatorContent,
        secondary = accentGlow,
        onSecondary = equalsContent,
        secondaryContainer = activeChipBg,
        onSecondaryContainer = activeChipContent,
        background = canvasBackground,
        onBackground = keyNumberContent,
        surface = displayCardSurface,
        onSurface = keyNumberContent,
        surfaceVariant = keyUtilityBg,
        onSurfaceVariant = subtleText,
        outline = displayBorder,
        outlineVariant = dividerColor,
        error = errorText,
        errorContainer = keyClearBg,
        onErrorContainer = keyClearContent
    )
} else {
    lightColorScheme(
        primary = equalsGradientStart,
        onPrimary = equalsContent,
        primaryContainer = keyOperatorBg,
        onPrimaryContainer = keyOperatorContent,
        secondary = accentGlow,
        onSecondary = equalsContent,
        secondaryContainer = activeChipBg,
        onSecondaryContainer = activeChipContent,
        background = canvasBackground,
        onBackground = keyNumberContent,
        surface = displayCardSurface,
        onSurface = keyNumberContent,
        surfaceVariant = keyUtilityBg,
        onSurfaceVariant = subtleText,
        outline = displayBorder,
        outlineVariant = dividerColor,
        error = errorText,
        errorContainer = keyClearBg,
        onErrorContainer = keyClearContent
    )
}

@Composable
private fun animateExtendedColors(target: PrismExtendedColors): PrismExtendedColors {
    val anim = tween<androidx.compose.ui.graphics.Color>(durationMillis = 280)
    return PrismExtendedColors(
        canvasBackground = animateColorAsState(target.canvasBackground, anim, label = "canvas").value,
        displayCardSurface = animateColorAsState(target.displayCardSurface, anim, label = "display").value,
        displayBorder = animateColorAsState(target.displayBorder, anim, label = "displayBorder").value,
        keyNumberBg = animateColorAsState(target.keyNumberBg, anim, label = "numBg").value,
        keyNumberContent = animateColorAsState(target.keyNumberContent, anim, label = "numContent").value,
        keyNumberBorder = animateColorAsState(target.keyNumberBorder, anim, label = "numBorder").value,
        keyUtilityBg = animateColorAsState(target.keyUtilityBg, anim, label = "utilBg").value,
        keyUtilityContent = animateColorAsState(target.keyUtilityContent, anim, label = "utilContent").value,
        keyOperatorBg = animateColorAsState(target.keyOperatorBg, anim, label = "opBg").value,
        keyOperatorContent = animateColorAsState(target.keyOperatorContent, anim, label = "opContent").value,
        keyScientificBg = animateColorAsState(target.keyScientificBg, anim, label = "sciBg").value,
        keyScientificContent = animateColorAsState(target.keyScientificContent, anim, label = "sciContent").value,
        keyClearBg = animateColorAsState(target.keyClearBg, anim, label = "clearBg").value,
        keyClearContent = animateColorAsState(target.keyClearContent, anim, label = "clearContent").value,
        equalsGradientStart = animateColorAsState(target.equalsGradientStart, anim, label = "eqStart").value,
        equalsGradientEnd = animateColorAsState(target.equalsGradientEnd, anim, label = "eqEnd").value,
        equalsContent = animateColorAsState(target.equalsContent, anim, label = "eqContent").value,
        activeChipBg = animateColorAsState(target.activeChipBg, anim, label = "chipBg").value,
        activeChipContent = animateColorAsState(target.activeChipContent, anim, label = "chipContent").value,
        accentGlow = animateColorAsState(target.accentGlow, anim, label = "glow").value,
        errorText = animateColorAsState(target.errorText, anim, label = "error").value,
        subtleText = animateColorAsState(target.subtleText, anim, label = "subtle").value,
        dividerColor = animateColorAsState(target.dividerColor, anim, label = "divider").value,
        isDark = target.isDark
    )
}
