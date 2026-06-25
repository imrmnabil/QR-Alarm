package com.bil.qralarm.data.datastore

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Default values applied when the user creates a brand-new alarm. */
data class DefaultSettings(
    val snoozeMinutes: Int = 9,
    val gradualVolume: Boolean = true,
    val vibrate: Boolean = true,
)

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsDataStore(private val context: Context) {

    private object Keys {
        val SNOOZE = intPreferencesKey("default_snooze_minutes")
        val GRADUAL = booleanPreferencesKey("default_gradual_volume")
        val VIBRATE = booleanPreferencesKey("default_vibrate")
    }

    val settings: Flow<DefaultSettings> = context.dataStore.data.map { prefs ->
        DefaultSettings(
            snoozeMinutes = prefs[Keys.SNOOZE] ?: 9,
            gradualVolume = prefs[Keys.GRADUAL] ?: true,
            vibrate = prefs[Keys.VIBRATE] ?: true,
        )
    }

    suspend fun setSnoozeMinutes(minutes: Int) {
        context.dataStore.edit { it[Keys.SNOOZE] = minutes }
    }

    suspend fun setGradualVolume(enabled: Boolean) {
        context.dataStore.edit { it[Keys.GRADUAL] = enabled }
    }

    suspend fun setVibrate(enabled: Boolean) {
        context.dataStore.edit { it[Keys.VIBRATE] = enabled }
    }
}
