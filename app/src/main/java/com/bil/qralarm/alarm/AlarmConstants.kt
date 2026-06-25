package com.bil.qralarm.alarm

/** Shared intent action/extra keys for the alarm pipeline. */
object AlarmConstants {
    const val EXTRA_ALARM_ID = "extra_alarm_id"

    const val ACTION_DISMISS = "com.bil.qralarm.action.DISMISS"
    const val ACTION_SNOOZE = "com.bil.qralarm.action.SNOOZE"

    /** Sentinel for "no alarm". */
    const val NO_ALARM_ID = -1L
}
