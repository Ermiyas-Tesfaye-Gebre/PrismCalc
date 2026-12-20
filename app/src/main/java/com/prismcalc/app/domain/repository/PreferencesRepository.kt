package com.prismcalc.app.domain.repository

import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.DarkModePreference
import com.prismcalc.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface PreferencesRepository {
    val preferences: Flow<UserPreferences>

    suspend fun setThemeStyle(style: AppThemeStyle)
    suspend fun setDarkMode(mode: DarkModePreference)
    suspend fun setCalculatorMode(mode: CalculatorMode)
    suspend fun setAngleUnit(unit: AngleUnit)
    suspend fun setDecimalPrecision(precision: Int)
    suspend fun setGroupingSeparator(enabled: Boolean)
    suspend fun setHapticsEnabled(enabled: Boolean)
    suspend fun setSoundEnabled(enabled: Boolean)
    suspend fun setRestoreLastSession(enabled: Boolean)
    suspend fun setScientificSuperscript(enabled: Boolean)
    suspend fun setQuickMemoryValue(value: String)
    suspend fun setFunctionToggles(isSecond: Boolean, isHyperbolic: Boolean)
    suspend fun saveSessionSnapshot(expression: String, cursor: Int, lastAnswer: String)
}
