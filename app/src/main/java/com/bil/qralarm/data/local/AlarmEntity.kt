package com.bil.qralarm.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.model.RepeatDays

@Entity(tableName = "alarms")
data class AlarmEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val repeatDaysMask: Int,
    val label: String,
    val enabled: Boolean,
    val soundUri: String?,
    val snoozeMinutes: Int,
    val gradualVolume: Boolean,
    val vibrate: Boolean,
    val requireScanToStop: Boolean,
    val requiredCodeId: Long?,
    val createdAt: Long,
)

fun AlarmEntity.toDomain(): Alarm = Alarm(
    id = id,
    hour = hour,
    minute = minute,
    repeatDays = RepeatDays(repeatDaysMask),
    label = label,
    enabled = enabled,
    soundUri = soundUri,
    snoozeMinutes = snoozeMinutes,
    gradualVolume = gradualVolume,
    vibrate = vibrate,
    requireScanToStop = requireScanToStop,
    requiredCodeId = requiredCodeId,
    createdAt = createdAt,
)

fun Alarm.toEntity(): AlarmEntity = AlarmEntity(
    id = id,
    hour = hour,
    minute = minute,
    repeatDaysMask = repeatDays.mask,
    label = label,
    enabled = enabled,
    soundUri = soundUri,
    snoozeMinutes = snoozeMinutes,
    gradualVolume = gradualVolume,
    vibrate = vibrate,
    requireScanToStop = requireScanToStop,
    requiredCodeId = requiredCodeId,
    createdAt = createdAt,
)
