package com.bil.qralarm.data.model

import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZonedDateTime

/**
 * Domain model for an alarm. [requiredCodeId] of null means "any saved code"
 * may be scanned to dismiss; non-null pins dismissal to one specific code.
 */
data class Alarm(
    val id: Long = 0,
    val hour: Int,
    val minute: Int,
    val repeatDays: RepeatDays = RepeatDays.NONE,
    val label: String = "",
    val enabled: Boolean = true,
    val soundUri: String? = null,
    val snoozeMinutes: Int = 9,
    val gradualVolume: Boolean = true,
    val vibrate: Boolean = true,
    val requireScanToStop: Boolean = true,
    val requiredCodeId: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
) {
    val time: LocalTime get() = LocalTime.of(hour, minute)

    /**
     * Next moment this alarm should fire, relative to [from]. For repeating
     * alarms this is the next matching weekday; for one-shots it is today or
     * tomorrow depending on whether the time has already passed.
     */
    fun nextTrigger(from: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime {
        val target = LocalTime.of(hour, minute)
        if (!repeatDays.isRepeating) {
            val todayCandidate = LocalDateTime.of(from.toLocalDate(), target).atZone(from.zone)
            return if (todayCandidate.isAfter(from)) todayCandidate
            else LocalDateTime.of(from.toLocalDate().plusDays(1), target).atZone(from.zone)
        }
        for (offset in 0..7) {
            val date: LocalDate = from.toLocalDate().plusDays(offset.toLong())
            if (date.dayOfWeek in repeatDays) {
                val candidate = LocalDateTime.of(date, target).atZone(from.zone)
                if (candidate.isAfter(from)) return candidate
            }
        }
        // Fallback (should not happen for a non-empty mask)
        return LocalDateTime.of(from.toLocalDate().plusDays(1), target).atZone(from.zone)
    }
}
