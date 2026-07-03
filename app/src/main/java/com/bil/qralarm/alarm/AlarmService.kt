package com.bil.qralarm.alarm

import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.core.content.ContextCompat
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.repository.AlarmRepository
import com.bil.qralarm.data.repository.SettingsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.Dispatchers
import javax.inject.Inject

/**
 * Foreground service that owns a ringing alarm: it plays the sound, drives the
 * vibrator, posts the full-screen notification, and (for repeating alarms)
 * re-arms the next occurrence. Dismiss/snooze are delivered as intent actions.
 */
@AndroidEntryPoint
class AlarmService : Service() {

    @Inject lateinit var repository: AlarmRepository
    @Inject lateinit var settingsRepository: SettingsRepository
    @Inject lateinit var scheduler: AlarmScheduler
    @Inject lateinit var notifier: AlarmNotifier

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var mediaPlayer: MediaPlayer? = null
    private var vibrator: Vibrator? = null
    private var wakeLock: PowerManager.WakeLock? = null

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmId = intent?.getLongExtra(AlarmConstants.EXTRA_ALARM_ID, AlarmConstants.NO_ALARM_ID)
            ?: AlarmConstants.NO_ALARM_ID

        when (intent?.action) {
            AlarmConstants.ACTION_DISMISS -> { dismiss(alarmId); return START_NOT_STICKY }
            AlarmConstants.ACTION_SNOOZE -> { snooze(alarmId); return START_NOT_STICKY }
            else -> startRinging(alarmId)
        }
        return START_STICKY
    }

    private fun startRinging(alarmId: Long) {
        if (alarmId == AlarmConstants.NO_ALARM_ID) { stopSelf(); return }
        scope.launch {
            val alarm = repository.getById(alarmId) ?: run { stopSelf(); return@launch }
            _ringingAlarmId.value = alarmId

            startForeground(alarm)
            acquireWakeLock()
            if (alarm.vibrate) startVibration()
            val settings = settingsRepository.current()
            // A null per-alarm soundUri means "follow the global default sound".
            val soundUri = alarm.soundUri ?: settings.defaultSoundUri
            startSound(soundUri, settings.gradualVolume)

            // Re-arm the next occurrence now so a repeating alarm survives even
            // if this process is killed before the user dismisses it.
            if (alarm.repeatDays.isRepeating) scheduler.schedule(alarm)
        }
    }

    private fun startForeground(alarm: Alarm) {
        val notification = notifier.buildRingingNotification(alarm)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(
                notifier.notificationId,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK,
            )
        } else {
            startForeground(notifier.notificationId, notification)
        }
    }

    private fun startSound(soundUri: String?, gradualVolume: Boolean) {
        val uri: Uri = soundUri?.let(Uri::parse)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        val attrs = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        mediaPlayer = MediaPlayer().apply {
            setAudioAttributes(attrs)
            setDataSource(this@AlarmService, uri)
            isLooping = true
            prepare()
            start()
        }

        if (gradualVolume) rampVolume() else mediaPlayer?.setVolume(1f, 1f)
    }

    /** Fades volume from quiet to full over ~30 seconds. */
    private fun rampVolume() {
        scope.launch {
            val steps = 30
            for (i in 1..steps) {
                if (!isActive) return@launch
                val level = i / steps.toFloat()
                mediaPlayer?.setVolume(level, level)
                delay(1000)
            }
        }
    }

    private fun startVibration() {
        val vib = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            (getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager).defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
        vibrator = vib
        val pattern = longArrayOf(0, 500, 500)
        vib.vibrate(VibrationEffect.createWaveform(pattern, 0))
    }

    private fun acquireWakeLock() {
        val pm = getSystemService(Context.POWER_SERVICE) as PowerManager
        @Suppress("DEPRECATION")
        wakeLock = pm.newWakeLock(
            PowerManager.FULL_WAKE_LOCK or PowerManager.ACQUIRE_CAUSES_WAKEUP,
            "qralarm:ringing",
        ).also { it.acquire(5 * 60 * 1000L) }
    }

    private fun dismiss(alarmId: Long) {
        scope.launch {
            if (alarmId != AlarmConstants.NO_ALARM_ID) repository.onDismissed(alarmId)
            stopEverything()
        }
    }

    private fun snooze(alarmId: Long) {
        scope.launch {
            val alarm = repository.getById(alarmId)
            // Snooze length is a global setting, not per-alarm.
            if (alarm != null) scheduler.snooze(alarm, settingsRepository.current().snoozeMinutes)
            stopEverything()
        }
    }

    private fun stopEverything() {
        _ringingAlarmId.value = null
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    private fun releaseResources() {
        runCatching { mediaPlayer?.stop() }
        mediaPlayer?.release()
        mediaPlayer = null
        vibrator?.cancel()
        vibrator = null
        if (wakeLock?.isHeld == true) wakeLock?.release()
        wakeLock = null
    }

    override fun onDestroy() {
        releaseResources()
        scope.cancel()
        if (_ringingAlarmId.value != null) _ringingAlarmId.value = null
        super.onDestroy()
    }

    companion object {
        private val _ringingAlarmId = MutableStateFlow<Long?>(null)

        /** Id of the alarm currently ringing, or null. Observed by the ring UI. */
        val ringingAlarmId: StateFlow<Long?> = _ringingAlarmId.asStateFlow()

        fun dismiss(context: Context, alarmId: Long) =
            send(context, AlarmConstants.ACTION_DISMISS, alarmId)

        fun snooze(context: Context, alarmId: Long) =
            send(context, AlarmConstants.ACTION_SNOOZE, alarmId)

        private fun send(context: Context, action: String, alarmId: Long) {
            val intent = Intent(context, AlarmService::class.java).apply {
                this.action = action
                putExtra(AlarmConstants.EXTRA_ALARM_ID, alarmId)
            }
            ContextCompat.startForegroundService(context, intent)
        }
    }
}
