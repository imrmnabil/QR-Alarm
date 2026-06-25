package com.bil.qralarm.alarm

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat

/**
 * Entry point when an alarm fires. Kept intentionally thin: it just hands off to
 * [AlarmService], which owns sound, vibration, the full-screen notification and
 * rescheduling of the next occurrence.
 */
class AlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val alarmId = intent.getLongExtra(AlarmConstants.EXTRA_ALARM_ID, AlarmConstants.NO_ALARM_ID)
        if (alarmId == AlarmConstants.NO_ALARM_ID) return

        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra(AlarmConstants.EXTRA_ALARM_ID, alarmId)
        }
        ContextCompat.startForegroundService(context, serviceIntent)
    }
}
