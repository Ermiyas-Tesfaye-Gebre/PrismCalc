package com.prismcalc.app.domain.model

data class UserPreferences(
    val themeStyle: AppThemeStyle = AppThemeStyle.OBSIDIAN,
    val darkMode: DarkModePreference = DarkModePreference.DARK,
    val calculatorMode: CalculatorMode = CalculatorMode.SIMPLE,
    val angleUnit: AngleUnit = AngleUnit.DEG,
    val decimalPrecision: Int = PRECISION_AUTO,
    val useGroupingSeparator: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val soundEnabled: Boolean = false,
    val restoreLastSession: Boolean = true,
    val useScientificSuperscript: Boolean = true,
    val lastExpression: String = "",
    val lastCursorPosition: Int = 0,
    val lastAnswer: String = "",
    val quickMemoryValue: String = "",
    val isSecondFunctionActive: Boolean = false,
    val isHyperbolicActive: Boolean = false
) {
    companion object {
        const val PRECISION_AUTO = -1
    }
}
