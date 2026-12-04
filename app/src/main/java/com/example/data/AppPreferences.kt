package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.ui.theme.AppThemeId
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.luminaDataStore: DataStore<Preferences> by preferencesDataStore(name = "lumina_prefs")

class AppPreferences(private val context: Context) {
    private object Keys {
        val SELECTED_THEME = stringPreferencesKey("selected_theme")
        val HAS_SEEDED_DEFAULTS = booleanPreferencesKey("has_seeded_defaults")
    }

    val selectedThemeFlow: Flow<AppThemeId> = context.luminaDataStore.data.map { prefs ->
        AppThemeId.fromKey(prefs[Keys.SELECTED_THEME])
    }

    suspend fun setSelectedTheme(themeId: AppThemeId) {
        context.luminaDataStore.edit { prefs ->
            prefs[Keys.SELECTED_THEME] = themeId.key
        }
    }

    suspend fun hasSeededDefaults(): Boolean {
        return context.luminaDataStore.data.map { prefs ->
            prefs[Keys.HAS_SEEDED_DEFAULTS] ?: false
        }.first()
    }

    suspend fun markDefaultsSeeded() {
        context.luminaDataStore.edit { prefs ->
            prefs[Keys.HAS_SEEDED_DEFAULTS] = true
        }
    }
}
