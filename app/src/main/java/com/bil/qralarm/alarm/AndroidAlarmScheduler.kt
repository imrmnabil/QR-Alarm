package com.bil.qralarm.alarm

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.bil.qralarm.data.model.Alarm
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AndroidAlarmScheduler @Inject constructor(
    @param:ApplicationContext private val context: Context,
) : AlarmScheduler {

    private val alarmManager = context.getSystemService(AlarmManager::class.java)

    override fun schedule(alarm: Alarm) {
        if (!alarm.enabled) return
        val triggerAt = alarm.nextTrigger().toInstant().toEpochMilli()
        setAlarmClock(alarm.id, triggerAt)
    }

    override fun snooze(alarm: Alarm, minutes: Int) {
        val triggerAt = ZonedDateTime.now().plusMinutes(minutes.toLong()).toInstant().toEpochMilli()
        setAlarmClock(alarm.id, triggerAt)
    }

    override fun cancel(alarmId: Long) {
        alarmManager.cancel(receiverPendingIntent(alarmId))
    }

    private fun setAlarmClock(alarmId: Long, triggerAtMillis: Long) {
        val showIntent = showPendingIntent(alarmId)
        val info = AlarmManager.AlarmClockInfo(triggerAtMillis, showIntent)
        alarmManager.setAlarmClock(info, receiverPendingIntent(alarmId))
    }

    /** PendingIntent fired when the alarm goes off → [AlarmReceiver]. */
    private fun receiverPendingIntent(alarmId: Long): PendingIntent {
        val intent = Intent(context, AlarmReceiver::class.java).apply {
            putExtra(AlarmConstants.EXTRA_ALARM_ID, alarmId)
        }
        return PendingIntent.getBroadcast(
            context,
            alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    /** PendingIntent backing the system "next alarm" chip → opens the app. */
    private fun showPendingIntent(alarmId: Long): PendingIntent {
        val intent = context.packageManager.getLaunchIntentForPackage(context.packageName)
        return PendingIntent.getActivity(
            context,
            Int.MAX_VALUE - alarmId.toInt(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
