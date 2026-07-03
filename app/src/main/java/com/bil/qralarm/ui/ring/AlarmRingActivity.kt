package com.bil.qralarm.ui.ring

import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil.qralarm.alarm.AlarmConstants
import com.bil.qralarm.alarm.AlarmService
import com.bil.qralarm.ui.theme.QRAlarmTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class AlarmRingActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        showOverLockscreen()

        val alarmId = intent.getLongExtra(AlarmConstants.EXTRA_ALARM_ID, AlarmConstants.NO_ALARM_ID)

        setContent {
            QRAlarmTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background,
                ) {
                    AlarmRingFlow(alarmId = alarmId, onFinish = { finishAndRemoveTask() })
                }
            }
        }
    }

    private fun showOverLockscreen() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O_MR1) {
            setShowWhenLocked(true)
            setTurnScreenOn(true)
        }
    }
}

private enum class RingStep { RING, SCAN, DISMISSED }

@Composable
private fun AlarmRingFlow(
    alarmId: Long,
    onFinish: () -> Unit,
    viewModel: RingViewModel = hiltViewModel(),
) {
    val context = LocalContext.current
    val alarm by viewModel.alarm.collectAsStateWithLifecycle()
    val codes by viewModel.savedCodes.collectAsStateWithLifecycle()
    val nextAlarm by viewModel.nextAlarm.collectAsStateWithLifecycle()
    val snoozeMinutes by viewModel.snoozeMinutes.collectAsStateWithLifecycle()
    val requireScan by viewModel.requireScan.collectAsStateWithLifecycle()
    var step by remember { mutableStateOf(RingStep.RING) }

    androidx.compose.runtime.LaunchedEffect(alarmId) { viewModel.load(alarmId) }

    val snooze: () -> Unit = {
        AlarmService.snooze(context, alarmId)
        onFinish()
    }
    val dismiss: () -> Unit = {
        AlarmService.dismiss(context, alarmId)
        step = RingStep.DISMISSED
    }

    when (step) {
        RingStep.RING -> RingScreen(
            alarm = alarm,
            requireScan = requireScan,
            snoozeMinutes = snoozeMinutes,
            onScanToStop = { step = RingStep.SCAN },
            onSnooze = snooze,
            onDismiss = dismiss,
        )

        RingStep.SCAN -> ScanToDismissScreen(
            alarm = alarm,
            codes = codes,
            onVerify = { raw, onResult -> viewModel.verifyScan(raw, onResult) },
            onMatched = dismiss,
            onSnooze = snooze,
            onBack = { step = RingStep.RING },
        )

        RingStep.DISMISSED -> DismissedScreen(nextAlarm = nextAlarm, onDone = onFinish)
    }
}
