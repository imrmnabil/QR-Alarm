package com.bil.qralarm.ui.ring

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.bil.qralarm.alarm.AlarmConstants
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.data.repository.AlarmRepository
import com.bil.qralarm.data.repository.ScanCodeRepository
import com.bil.qralarm.data.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RingViewModel @Inject constructor(
    private val alarmRepository: AlarmRepository,
    private val scanCodeRepository: ScanCodeRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private var alarmId: Long = AlarmConstants.NO_ALARM_ID

    private val _alarm = MutableStateFlow<Alarm?>(null)
    val alarm: StateFlow<Alarm?> = _alarm.asStateFlow()

    private val ringingId = MutableStateFlow(AlarmConstants.NO_ALARM_ID)

    // Whether a scan is genuinely required to dismiss. Defaults to true so we never offer a plain
    // "Dismiss" before we've confirmed there's no code to scan (fail safe toward requiring a scan).
    private val _requireScan = MutableStateFlow(true)
    val requireScan: StateFlow<Boolean> = _requireScan.asStateFlow()

    val savedCodes: StateFlow<List<ScanCode>> = scanCodeRepository.codes.stateIn(
        viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList(),
    )

    /** Global snooze length, shown on the ring screen and used when the user taps snooze. */
    val snoozeMinutes: StateFlow<Int> = settingsRepository.settings
        .map { it.snoozeMinutes }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), 9)

    /** Soonest enabled alarm that isn't the one currently ringing — for the Dismissed screen. */
    val nextAlarm: StateFlow<Alarm?> =
        combine(alarmRepository.alarms, ringingId) { alarms, current ->
            alarms.filter { it.enabled && it.id != current }.minByOrNull { it.nextTrigger() }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun load(id: Long) {
        if (alarmId == id && _alarm.value != null) return
        alarmId = id
        ringingId.value = id
        viewModelScope.launch {
            val loaded = alarmRepository.getById(id)
            _alarm.value = loaded
            _requireScan.value = loaded?.let { resolveRequireScan(it) } ?: false
        }
    }

    /**
     * Scan is only required if the alarm asks for it AND a code that satisfies its requirement
     * still exists. If all (or the specific required) codes were deleted, requiring a scan would
     * lock the user out, so we fall back to allowing a plain dismiss.
     */
    private suspend fun resolveRequireScan(alarm: Alarm): Boolean {
        if (!alarm.requireScanToStop) return false
        val codes = scanCodeRepository.getAll()
        return when (val requiredId = alarm.requiredCodeId) {
            null -> codes.isNotEmpty()
            else -> codes.any { it.id == requiredId }
        }
    }

    /** Checks a live scan against the alarm's dismissal requirement. */
    fun verifyScan(rawValue: String, onResult: (Boolean) -> Unit) {
        val requiredCodeId = _alarm.value?.requiredCodeId
        viewModelScope.launch {
            onResult(scanCodeRepository.matches(rawValue, requiredCodeId))
        }
    }
}
