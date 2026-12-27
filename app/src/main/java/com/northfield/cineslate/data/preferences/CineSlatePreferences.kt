package com.northfield.cineslate.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import java.util.WeakHashMap

private val cineDataStoreLock = Any()
private val cineDataStoreByAppContext = WeakHashMap<Context, DataStore<Preferences>>()

private fun getCineSlateDataStore(context: Context): DataStore<Preferences> {
    val appContext = context.applicationContext ?: context
    return synchronized(cineDataStoreLock) {
        cineDataStoreByAppContext.getOrPut(appContext) {
            PreferenceDataStoreFactory.create(
                produceFile = { appContext.preferencesDataStoreFile("cineslate_prefs") },
            )
        }
    }
}

enum class ThemePreference(val label: String) {
    SYSTEM("System"),
    DARK("OLED Dark"),
    LIGHT("Daylight"),
    ;

    companion object {
        fun fromRaw(raw: String?): ThemePreference = entries.firstOrNull { it.name == raw } ?: DARK
    }
}

data class UserPrefsSnapshot(
    val activeProductionId: Long = 0L,
    val themePreference: ThemePreference = ThemePreference.DARK,
    val useDynamicColor: Boolean = false,
    val proPreviewEnabled: Boolean = false,
    val hapticClapEnabled: Boolean = true,
    val torchSyncEnabled: Boolean = false,
    val lastSyncEpochMs: Long = 0L,
    val lastSyncLabel: String = "Local Only",
)

class CineSlatePreferences(private val context: Context) {
    private val dataStore = getCineSlateDataStore(context)

    val preferencesFlow: Flow<UserPrefsSnapshot> = dataStore.data.map { prefs ->
        UserPrefsSnapshot(
            activeProductionId = prefs[KEY_ACTIVE_PRODUCTION_ID] ?: 0L,
            themePreference = ThemePreference.fromRaw(prefs[KEY_THEME_PREF]),
            useDynamicColor = prefs[KEY_DYNAMIC_COLOR] ?: false,
            proPreviewEnabled = prefs[KEY_PRO_PREVIEW] ?: false,
            hapticClapEnabled = prefs[KEY_HAPTIC_CLAP] ?: true,
            torchSyncEnabled = prefs[KEY_TORCH_SYNC] ?: false,
            lastSyncEpochMs = prefs[KEY_LAST_SYNC_MS] ?: 0L,
            lastSyncLabel = prefs[KEY_LAST_SYNC_LABEL] ?: "Local Only",
        )
    }

    suspend fun getSnapshot(): UserPrefsSnapshot = withContext(Dispatchers.IO) {
        preferencesFlow.first()
    }

    suspend fun setActiveProductionId(id: Long) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_ACTIVE_PRODUCTION_ID] = id }
        }
    }

    suspend fun setThemePreference(pref: ThemePreference) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_THEME_PREF] = pref.name }
        }
    }

    suspend fun setUseDynamicColor(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_DYNAMIC_COLOR] = enabled }
        }
    }

    suspend fun setProPreviewEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_PRO_PREVIEW] = enabled }
        }
    }

    suspend fun setHapticClapEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_HAPTIC_CLAP] = enabled }
        }
    }

    suspend fun setTorchSyncEnabled(enabled: Boolean) {
        withContext(Dispatchers.IO) {
            dataStore.edit { it[KEY_TORCH_SYNC] = enabled }
        }
    }

    suspend fun updateSyncStatus(epochMs: Long, label: String) {
        withContext(Dispatchers.IO) {
            dataStore.edit {
                it[KEY_LAST_SYNC_MS] = epochMs
                it[KEY_LAST_SYNC_LABEL] = label
            }
        }
    }

    private companion object {
        val KEY_ACTIVE_PRODUCTION_ID = longPreferencesKey("active_production_id")
        val KEY_THEME_PREF = stringPreferencesKey("theme_pref")
        val KEY_DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val KEY_PRO_PREVIEW = booleanPreferencesKey("pro_preview_enabled")
        val KEY_HAPTIC_CLAP = booleanPreferencesKey("haptic_clap")
        val KEY_TORCH_SYNC = booleanPreferencesKey("torch_sync")
        val KEY_LAST_SYNC_MS = longPreferencesKey("last_sync_ms")
        val KEY_LAST_SYNC_LABEL = stringPreferencesKey("last_sync_label")
    }
}
