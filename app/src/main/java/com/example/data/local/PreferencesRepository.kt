package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.AppLanguage
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.ritikDataStore: DataStore<Preferences> by preferencesDataStore(name = "ritik_preferences")

class PreferencesRepository(private val context: Context) {
    private val keyLanguage = stringPreferencesKey("app_language")
    private val keyTheme = stringPreferencesKey("theme_mode")

    val languageFlow: Flow<AppLanguage> = context.ritikDataStore.data.map { prefs ->
        when (prefs[keyLanguage]) {
            AppLanguage.ENGLISH.code -> AppLanguage.ENGLISH
            else -> AppLanguage.HINGLISH
        }
    }

    val themeModeFlow: Flow<ThemeMode> = context.ritikDataStore.data.map { prefs ->
        when (prefs[keyTheme]) {
            ThemeMode.LIGHT.name -> ThemeMode.LIGHT
            ThemeMode.SYSTEM.name -> ThemeMode.SYSTEM
            else -> ThemeMode.DARK
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.ritikDataStore.edit { it[keyLanguage] = language.code }
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.ritikDataStore.edit { it[keyTheme] = mode.name }
    }
}
