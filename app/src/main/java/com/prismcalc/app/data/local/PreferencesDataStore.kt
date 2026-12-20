package com.prismcalc.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.DarkModePreference
import com.prismcalc.app.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.prismCalcDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "prismcalc_preferences"
)

class PreferencesDataStore(private val context: Context) {

    private object Keys {
        val THEME_STYLE = stringPreferencesKey("theme_style")
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val CALCULATOR_MODE = stringPreferencesKey("calculator_mode")
        val ANGLE_UNIT = stringPreferencesKey("angle_unit")
        val DECIMAL_PRECISION = intPreferencesKey("decimal_precision")
        val GROUPING_SEPARATOR = booleanPreferencesKey("grouping_separator")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val RESTORE_LAST_SESSION = booleanPreferencesKey("restore_last_session")
        val SCIENTIFIC_SUPERSCRIPT = booleanPreferencesKey("scientific_superscript")
        val LAST_EXPRESSION = stringPreferencesKey("last_expression")
        val LAST_CURSOR = intPreferencesKey("last_cursor")
        val LAST_ANSWER = stringPreferencesKey("last_answer")
        val QUICK_MEMORY = stringPreferencesKey("quick_memory")
        val SECOND_ACTIVE = booleanPreferencesKey("second_active")
        val HYPERBOLIC_ACTIVE = booleanPreferencesKey("hyperbolic_active")
    }

    val preferencesFlow: Flow<UserPreferences> = context.prismCalcDataStore.data.map { prefs ->
        UserPreferences(
            themeStyle = prefs[Keys.THEME_STYLE].toEnumOrDefault(AppThemeStyle.OBSIDIAN),
            darkMode = prefs[Keys.DARK_MODE].toEnumOrDefault(DarkModePreference.DARK),
            calculatorMode = prefs[Keys.CALCULATOR_MODE].toEnumOrDefault(CalculatorMode.SIMPLE),
            angleUnit = prefs[Keys.ANGLE_UNIT].toEnumOrDefault(AngleUnit.DEG),
            decimalPrecision = prefs[Keys.DECIMAL_PRECISION] ?: UserPreferences.PRECISION_AUTO,
            useGroupingSeparator = prefs[Keys.GROUPING_SEPARATOR] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: false,
            restoreLastSession = prefs[Keys.RESTORE_LAST_SESSION] ?: true,
            useScientificSuperscript = prefs[Keys.SCIENTIFIC_SUPERSCRIPT] ?: true,
            lastExpression = prefs[Keys.LAST_EXPRESSION] ?: "",
            lastCursorPosition = prefs[Keys.LAST_CURSOR] ?: 0,
            lastAnswer = prefs[Keys.LAST_ANSWER] ?: "",
            quickMemoryValue = prefs[Keys.QUICK_MEMORY] ?: "",
            isSecondFunctionActive = prefs[Keys.SECOND_ACTIVE] ?: false,
            isHyperbolicActive = prefs[Keys.HYPERBOLIC_ACTIVE] ?: false
        )
    }

    suspend fun setThemeStyle(style: AppThemeStyle) {
        context.prismCalcDataStore.edit { it[Keys.THEME_STYLE] = style.name }
    }

    suspend fun setDarkMode(mode: DarkModePreference) {
        context.prismCalcDataStore.edit { it[Keys.DARK_MODE] = mode.name }
    }

    suspend fun setCalculatorMode(mode: CalculatorMode) {
        context.prismCalcDataStore.edit { it[Keys.CALCULATOR_MODE] = mode.name }
    }

    suspend fun setAngleUnit(unit: AngleUnit) {
        context.prismCalcDataStore.edit { it[Keys.ANGLE_UNIT] = unit.name }
    }

    suspend fun setDecimalPrecision(precision: Int) {
        context.prismCalcDataStore.edit { it[Keys.DECIMAL_PRECISION] = precision }
    }

    suspend fun setGroupingSeparator(enabled: Boolean) {
        context.prismCalcDataStore.edit { it[Keys.GROUPING_SEPARATOR] = enabled }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.prismCalcDataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.prismCalcDataStore.edit { it[Keys.SOUND_ENABLED] = enabled }
    }

    suspend fun setRestoreLastSession(enabled: Boolean) {
        context.prismCalcDataStore.edit { it[Keys.RESTORE_LAST_SESSION] = enabled }
    }

    suspend fun setScientificSuperscript(enabled: Boolean) {
        context.prismCalcDataStore.edit { it[Keys.SCIENTIFIC_SUPERSCRIPT] = enabled }
    }

    suspend fun setQuickMemoryValue(value: String) {
        context.prismCalcDataStore.edit { it[Keys.QUICK_MEMORY] = value }
    }

    suspend fun setFunctionToggles(isSecond: Boolean, isHyperbolic: Boolean) {
        context.prismCalcDataStore.edit {
            it[Keys.SECOND_ACTIVE] = isSecond
            it[Keys.HYPERBOLIC_ACTIVE] = isHyperbolic
        }
    }

    suspend fun saveSessionSnapshot(expression: String, cursor: Int, lastAnswer: String) {
        context.prismCalcDataStore.edit {
            it[Keys.LAST_EXPRESSION] = expression
            it[Keys.LAST_CURSOR] = cursor
            it[Keys.LAST_ANSWER] = lastAnswer
        }
    }

    private inline fun <reified T : Enum<T>> String?.toEnumOrDefault(default: T): T {
        if (this == null) return default
        return runCatching { enumValueOf<T>(this) }.getOrDefault(default)
    }
}
