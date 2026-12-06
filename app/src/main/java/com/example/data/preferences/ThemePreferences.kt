package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.majelisDataStore: DataStore<Preferences> by preferencesDataStore(name = "majelis_prefs")

class ThemePreferences(context: Context) {
    private val dataStore = context.applicationContext.majelisDataStore

    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val ARABIC_FONT_SP = floatPreferencesKey("arabic_font_sp")
        val LATIN_FONT_SP = floatPreferencesKey("latin_font_sp")
    }

    val isDarkMode: Flow<Boolean> = dataStore.data.map { prefs ->
        prefs[Keys.IS_DARK_MODE] ?: false
    }

    val arabicFontSizeSp: Flow<Float> = dataStore.data.map { prefs ->
        prefs[Keys.ARABIC_FONT_SP] ?: 28f
    }

    val latinFontSizeSp: Flow<Float> = dataStore.data.map { prefs ->
        prefs[Keys.LATIN_FONT_SP] ?: 15f
    }

    suspend fun setDarkMode(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.IS_DARK_MODE] = enabled
        }
    }

    suspend fun updateFontSizes(arabicSp: Float, latinSp: Float) {
        dataStore.edit { prefs ->
            prefs[Keys.ARABIC_FONT_SP] = arabicSp.coerceIn(20f, 44f)
            prefs[Keys.LATIN_FONT_SP] = latinSp.coerceIn(12f, 26f)
        }
    }
}
