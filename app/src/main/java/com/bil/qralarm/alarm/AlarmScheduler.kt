package com.bil.qralarm.alarm

import com.bil.qralarm.data.model.Alarm

/** Schedules and cancels OS-level alarm triggers. */
interface AlarmScheduler {
    /** Schedules the next occurrence of [alarm]. No-op if the alarm is disabled. */
    fun schedule(alarm: Alarm)

    /** Cancels any pending trigger for the given alarm id. */
    fun cancel(alarmId: Long)

    /** Schedules a snooze that re-fires [alarm] after [minutes]. */
    fun snooze(alarm: Alarm, minutes: Int)
}
