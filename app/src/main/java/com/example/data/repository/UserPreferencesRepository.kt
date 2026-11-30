package com.example.data.repository

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.data.model.ThemeMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "ket_settings")

data class UserPreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val preferredLanguage: String = "All Languages",
    val radioStreamUrl: String = "https://stream.radioparadise.com/aac-128",
    val appDownloadLink: String = ""
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val PREFERRED_LANGUAGE = stringPreferencesKey("preferred_language")
        val RADIO_URL = stringPreferencesKey("radio_stream_url")
        val APP_DOWNLOAD_LINK = stringPreferencesKey("app_download_link")
    }

    val preferences: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        val themeStr = prefs[Keys.THEME_MODE] ?: ThemeMode.SYSTEM.name
        val theme = runCatching { ThemeMode.valueOf(themeStr) }.getOrDefault(ThemeMode.SYSTEM)
        UserPreferences(
            themeMode = theme,
            preferredLanguage = prefs[Keys.PREFERRED_LANGUAGE] ?: "All Languages",
            radioStreamUrl = prefs[Keys.RADIO_URL] ?: "https://stream.radioparadise.com/aac-128",
            appDownloadLink = prefs[Keys.APP_DOWNLOAD_LINK] ?: ""
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.dataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setPreferredLanguage(language: String) {
        context.dataStore.edit { it[Keys.PREFERRED_LANGUAGE] = language }
    }

    suspend fun setRadioStreamUrl(url: String) {
        context.dataStore.edit { it[Keys.RADIO_URL] = url.trim() }
    }

    suspend fun setAppDownloadLink(url: String) {
        context.dataStore.edit { it[Keys.APP_DOWNLOAD_LINK] = url.trim() }
    }
}
