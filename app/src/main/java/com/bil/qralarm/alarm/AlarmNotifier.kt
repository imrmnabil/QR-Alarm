package com.bil.qralarm.alarm

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import com.bil.qralarm.QRAlarmApp
import com.bil.qralarm.R
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.ui.ring.AlarmRingActivity
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.format.DateTimeFormatter
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AlarmNotifier @Inject constructor(
    @param:ApplicationContext private val context: Context,
) {
    /** Stable notification id for the single in-flight ringing alarm. */
    val notificationId: Int = 1001

    fun buildRingingNotification(alarm: Alarm): Notification {
        val fullScreenIntent = Intent(context, AlarmRingActivity::class.java).apply {
            putExtra(AlarmConstants.EXTRA_ALARM_ID, alarm.id)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val fullScreenPending = PendingIntent.getActivity(
            context,
            alarm.id.toInt(),
            fullScreenIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val timeText = alarm.time.format(DateTimeFormatter.ofPattern("h:mm a", Locale.getDefault()))
        val label = alarm.label.ifBlank { context.getString(R.string.alarm_default_label) }

        return NotificationCompat.Builder(context, QRAlarmApp.CHANNEL_ALARM)
            .setSmallIcon(R.drawable.ic_alarm)
            .setContentTitle(label)
            .setContentText(timeText)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setOngoing(true)
            .setAutoCancel(false)
            .setFullScreenIntent(fullScreenPending, true)
            .setContentIntent(fullScreenPending)
            .build()
    }
}
