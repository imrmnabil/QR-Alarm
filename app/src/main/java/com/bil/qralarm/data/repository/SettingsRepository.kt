package com.bil.qralarm.data.repository

import com.bil.qralarm.data.datastore.DefaultSettings
import com.bil.qralarm.data.datastore.SettingsDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val store: SettingsDataStore,
) {
    val settings: Flow<DefaultSettings> = store.settings

    suspend fun current(): DefaultSettings = store.settings.first()

    suspend fun setSnoozeMinutes(minutes: Int) = store.setSnoozeMinutes(minutes)
    suspend fun setGradualVolume(enabled: Boolean) = store.setGradualVolume(enabled)
    suspend fun setDefaultSound(uri: String?) = store.setDefaultSound(uri)
}
