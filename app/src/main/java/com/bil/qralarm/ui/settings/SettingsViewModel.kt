package com.bil.qralarm.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil.qralarm.data.datastore.DefaultSettings
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.data.repository.AlarmRepository
import com.bil.qralarm.data.repository.ScanCodeRepository
import com.bil.qralarm.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val scanCodeRepository: ScanCodeRepository,
    private val settingsRepository: SettingsRepository,
    private val alarmRepository: AlarmRepository,
) : ViewModel() {

    val codes: StateFlow<List<ScanCode>> = scanCodeRepository.codes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList(),
    )

    val settings: StateFlow<DefaultSettings> = settingsRepository.settings.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), DefaultSettings(),
    )

    fun deleteCode(code: ScanCode) = viewModelScope.launch {
        if (codes.value.size <= 1) return@launch          // never remove the last code
        alarmRepository.clearRequiredCode(code.id)          // pinned alarms fall back to "any code"
        scanCodeRepository.delete(code)
    }
    fun setSound(uri: String?) = viewModelScope.launch { settingsRepository.setDefaultSound(uri) }
    fun setSnooze(min: Int) = viewModelScope.launch { settingsRepository.setSnoozeMinutes(min) }
    fun setGradualVolume(on: Boolean) = viewModelScope.launch { settingsRepository.setGradualVolume(on) }
}
