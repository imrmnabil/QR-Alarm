package com.bil.qralarm

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class QRAlarmApp : Application() {

    override fun onCreate() {
        super.onCreate()
        createNotificationChannels()
    }

    private fun createNotificationChannels() {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val alarmChannel = NotificationChannel(
            CHANNEL_ALARM,
            getString(R.string.channel_alarm_name),
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = getString(R.string.channel_alarm_desc)
            setBypassDnd(true)
            enableVibration(true)
            setSound(null, null) // sound handled by AlarmService for finer control
        }
        manager.createNotificationChannel(alarmChannel)
    }

    companion object {
        const val CHANNEL_ALARM = "qralarm.alarm"
    }
}
