package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "masjid_connect_prefs")

data class UserPreferences(
    val darkMode: String = "SYSTEM",          // SYSTEM, LIGHT, DARK
    val fiqhSchool: String = "UNSET",         // UNSET, HANAFI, SHAFII, GENERAL
    val contentLanguage: String = "BOTH",     // BOTH, EN, UR
    val hapticsEnabled: Boolean = true,
    val selectedMosqueId: String = "kahuta_markazi",
    val lastCloudSyncMillis: Long = 0L
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val DARK_MODE = stringPreferencesKey("dark_mode")
        val FIQH_SCHOOL = stringPreferencesKey("fiqh_school")
        val CONTENT_LANGUAGE = stringPreferencesKey("content_language")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val SELECTED_MOSQUE_ID = stringPreferencesKey("selected_mosque_id")
        val LAST_CLOUD_SYNC_MILLIS = longPreferencesKey("last_cloud_sync_millis")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            darkMode = prefs[Keys.DARK_MODE] ?: "SYSTEM",
            fiqhSchool = prefs[Keys.FIQH_SCHOOL] ?: "UNSET",
            contentLanguage = prefs[Keys.CONTENT_LANGUAGE] ?: "BOTH",
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
            selectedMosqueId = prefs[Keys.SELECTED_MOSQUE_ID] ?: "kahuta_markazi",
            lastCloudSyncMillis = prefs[Keys.LAST_CLOUD_SYNC_MILLIS] ?: 0L
        )
    }

    suspend fun setDarkMode(mode: String) {
        context.dataStore.edit { it[Keys.DARK_MODE] = mode }
    }

    suspend fun setFiqhSchool(school: String) {
        context.dataStore.edit { it[Keys.FIQH_SCHOOL] = school }
    }

    suspend fun setContentLanguage(lang: String) {
        context.dataStore.edit { it[Keys.CONTENT_LANGUAGE] = lang }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun setSelectedMosqueId(mosqueId: String) {
        context.dataStore.edit { it[Keys.SELECTED_MOSQUE_ID] = mosqueId }
    }

    suspend fun setLastCloudSyncMillis(millis: Long) {
        context.dataStore.edit { it[Keys.LAST_CLOUD_SYNC_MILLIS] = millis }
    }
}
