package com.mathdroid.app.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore("mathdroid_prefs")

data class AppSettings(
    val isDarkTheme: Boolean = true,
    val angleMode: String = "DEGREES",
    val precision: Int = 10,
    val hapticFeedback: Boolean = true,
    val saveHistory: Boolean = true,
    val historyLimit: Int = 500,
    val fontSize: String = "MEDIUM"
)

@Singleton
class AppPreferences @Inject constructor(@ApplicationContext private val context: Context) {
    private object Keys {
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val ANGLE_MODE = stringPreferencesKey("angle_mode")
        val PRECISION = intPreferencesKey("precision")
        val HAPTIC = booleanPreferencesKey("haptic")
        val SAVE_HISTORY = booleanPreferencesKey("save_history")
        val HISTORY_LIMIT = intPreferencesKey("history_limit")
        val FONT_SIZE = stringPreferencesKey("font_size")
    }

    val settings: Flow<AppSettings> = context.dataStore.data.catch { emit(emptyPreferences()) }.map { prefs ->
        AppSettings(
            isDarkTheme = prefs[Keys.DARK_THEME] ?: true,
            angleMode = prefs[Keys.ANGLE_MODE] ?: "DEGREES",
            precision = prefs[Keys.PRECISION] ?: 10,
            hapticFeedback = prefs[Keys.HAPTIC] ?: true,
            saveHistory = prefs[Keys.SAVE_HISTORY] ?: true,
            historyLimit = prefs[Keys.HISTORY_LIMIT] ?: 500,
            fontSize = prefs[Keys.FONT_SIZE] ?: "MEDIUM"
        )
    }

    suspend fun setDarkTheme(enabled: Boolean) = context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    suspend fun setAngleMode(mode: String) = context.dataStore.edit { it[Keys.ANGLE_MODE] = mode }
    suspend fun setPrecision(precision: Int) = context.dataStore.edit { it[Keys.PRECISION] = precision }
    suspend fun setHaptic(enabled: Boolean) = context.dataStore.edit { it[Keys.HAPTIC] = enabled }
    suspend fun setSaveHistory(enabled: Boolean) = context.dataStore.edit { it[Keys.SAVE_HISTORY] = enabled }
    suspend fun setHistoryLimit(limit: Int) = context.dataStore.edit { it[Keys.HISTORY_LIMIT] = limit }
    suspend fun setFontSize(size: String) = context.dataStore.edit { it[Keys.FONT_SIZE] = size }
}
