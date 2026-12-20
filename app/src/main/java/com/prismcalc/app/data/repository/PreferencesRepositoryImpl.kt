package com.prismcalc.app.data.repository

import com.prismcalc.app.data.local.PreferencesDataStore
import com.prismcalc.app.di.IoDispatcher
import com.prismcalc.app.domain.model.AngleUnit
import com.prismcalc.app.domain.model.AppThemeStyle
import com.prismcalc.app.domain.model.CalculatorMode
import com.prismcalc.app.domain.model.DarkModePreference
import com.prismcalc.app.domain.model.UserPreferences
import com.prismcalc.app.domain.repository.PreferencesRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PreferencesRepositoryImpl @Inject constructor(
    private val dataStore: PreferencesDataStore,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : PreferencesRepository {

    override val preferences: Flow<UserPreferences> = dataStore.preferencesFlow

    override suspend fun setThemeStyle(style: AppThemeStyle) = withContext(ioDispatcher) {
        dataStore.setThemeStyle(style)
    }

    override suspend fun setDarkMode(mode: DarkModePreference) = withContext(ioDispatcher) {
        dataStore.setDarkMode(mode)
    }

    override suspend fun setCalculatorMode(mode: CalculatorMode) = withContext(ioDispatcher) {
        dataStore.setCalculatorMode(mode)
    }

    override suspend fun setAngleUnit(unit: AngleUnit) = withContext(ioDispatcher) {
        dataStore.setAngleUnit(unit)
    }

    override suspend fun setDecimalPrecision(precision: Int) = withContext(ioDispatcher) {
        dataStore.setDecimalPrecision(precision)
    }

    override suspend fun setGroupingSeparator(enabled: Boolean) = withContext(ioDispatcher) {
        dataStore.setGroupingSeparator(enabled)
    }

    override suspend fun setHapticsEnabled(enabled: Boolean) = withContext(ioDispatcher) {
        dataStore.setHapticsEnabled(enabled)
    }

    override suspend fun setSoundEnabled(enabled: Boolean) = withContext(ioDispatcher) {
        dataStore.setSoundEnabled(enabled)
    }

    override suspend fun setRestoreLastSession(enabled: Boolean) = withContext(ioDispatcher) {
        dataStore.setRestoreLastSession(enabled)
    }

    override suspend fun setScientificSuperscript(enabled: Boolean) = withContext(ioDispatcher) {
        dataStore.setScientificSuperscript(enabled)
    }

    override suspend fun setQuickMemoryValue(value: String) = withContext(ioDispatcher) {
        dataStore.setQuickMemoryValue(value)
    }

    override suspend fun setFunctionToggles(isSecond: Boolean, isHyperbolic: Boolean) =
        withContext(ioDispatcher) {
            dataStore.setFunctionToggles(isSecond, isHyperbolic)
        }

    override suspend fun saveSessionSnapshot(expression: String, cursor: Int, lastAnswer: String) =
        withContext(ioDispatcher) {
            dataStore.saveSessionSnapshot(expression, cursor, lastAnswer)
        }
}
