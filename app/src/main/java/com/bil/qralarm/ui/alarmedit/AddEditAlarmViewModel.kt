package com.bil.qralarm.ui.alarmedit

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.data.repository.AlarmRepository
import com.bil.qralarm.data.repository.ScanCodeRepository
import com.bil.qralarm.data.repository.SettingsRepository
import com.bil.qralarm.ui.navigation.Routes
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.LocalTime
import javax.inject.Inject

data class AlarmEditState(
    val alarm: Alarm,
    val isNew: Boolean,
    val defaultSoundUri: String?,
)

@HiltViewModel
class AddEditAlarmViewModel @Inject constructor(
    private val alarmRepository: AlarmRepository,
    private val scanCodeRepository: ScanCodeRepository,
    private val settingsRepository: SettingsRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val alarmId: Long = savedStateHandle.get<Long>(Routes.ALARM_ID_ARG) ?: Routes.NEW_ALARM_ID

    private val _state = MutableStateFlow<AlarmEditState?>(null)
    val state: StateFlow<AlarmEditState?> = _state.asStateFlow()

    val savedCodes: StateFlow<List<ScanCode>> = scanCodeRepository.codes.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList(),
    )

    init {
        viewModelScope.launch {
            val existing = if (alarmId != Routes.NEW_ALARM_ID) alarmRepository.getById(alarmId) else null
            val defaults = settingsRepository.current()
            _state.value = if (existing != null) {
                AlarmEditState(existing, isNew = false, defaultSoundUri = defaults.defaultSoundUri)
            } else {
                val now = LocalTime.now()
                AlarmEditState(
                    Alarm(hour = now.hour, minute = now.minute),
                    isNew = true,
                    defaultSoundUri = defaults.defaultSoundUri,
                )
            }
        }
    }

    private fun update(transform: (Alarm) -> Alarm) {
        _state.value = _state.value?.let { it.copy(alarm = transform(it.alarm)) }
    }

    fun setTime(hour: Int, minute: Int) = update { it.copy(hour = hour, minute = minute) }
    fun toggleDay(day: DayOfWeek) = update { it.copy(repeatDays = it.repeatDays.toggle(day)) }
    fun setSound(uri: String?) = update { it.copy(soundUri = uri) }
    fun setLabel(label: String) = update { it.copy(label = label) }
    fun setVibrate(enabled: Boolean) = update { it.copy(vibrate = enabled) }
    fun setRequireScan(enabled: Boolean) = update { it.copy(requireScanToStop = enabled) }
    fun setRequiredCode(codeId: Long?) = update { it.copy(requiredCodeId = codeId) }

    fun save(onDone: () -> Unit) {
        val alarm = _state.value?.alarm ?: return
        viewModelScope.launch {
            // Never persist "require scan" with no codes to scan — the alarm would be undismissable.
            val safe = if (scanCodeRepository.getAll().isEmpty()) {
                alarm.copy(requireScanToStop = false)
            } else {
                alarm
            }
            alarmRepository.save(safe.copy(enabled = true))
            onDone()
        }
    }

    fun delete(onDone: () -> Unit) {
        val alarm = _state.value?.alarm ?: return
        viewModelScope.launch {
            if (alarm.id != 0L) alarmRepository.delete(alarm)
            onDone()
        }
    }
}
