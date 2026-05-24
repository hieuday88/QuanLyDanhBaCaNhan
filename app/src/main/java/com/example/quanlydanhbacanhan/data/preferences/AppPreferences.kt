package com.example.quanlydanhbacanhan.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

private const val PREFERENCES_NAME = "app_preferences"
private const val DEFAULT_LANGUAGE_CODE = "vi"

private val Context.dataStore by preferencesDataStore(name = PREFERENCES_NAME)

data class AppPreferencesState(
    val isDarkMode: Boolean = false,
    val language: String = DEFAULT_LANGUAGE_CODE
)

class AppPreferences(private val context: Context) {
    private object Keys {
        val darkModeEnabled: Preferences.Key<Boolean> = booleanPreferencesKey("dark_mode_enabled")
        val languageCode: Preferences.Key<String> = stringPreferencesKey("language_code")
    }

    val state: Flow<AppPreferencesState> =
        context.dataStore.data
            .map { preferences ->
                AppPreferencesState(
                    isDarkMode = preferences[Keys.darkModeEnabled] ?: false,
                    language = preferences[Keys.languageCode] ?: DEFAULT_LANGUAGE_CODE
                )
            }
            .distinctUntilChanged()

    val isDarkMode: Flow<Boolean> = state.map { it.isDarkMode }.distinctUntilChanged()

    val language: Flow<String> = state.map { it.language }.distinctUntilChanged()

    suspend fun setDarkMode(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[Keys.darkModeEnabled] = enabled
        }
    }

    suspend fun setLanguage(languageCode: String) {
        context.dataStore.edit { preferences ->
            preferences[Keys.languageCode] = languageCode
        }
    }
}
