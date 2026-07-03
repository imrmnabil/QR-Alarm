package com.bil.qralarm.ui.ring

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.ui.components.MiniCodeGlyph
import com.bil.qralarm.ui.components.amPmText
import com.bil.qralarm.ui.components.timeText
import com.bil.qralarm.ui.preview.sampleAlarm
import com.bil.qralarm.ui.theme.QRAlarmTheme

@Composable
fun RingScreen(
    alarm: Alarm?,
    snoozeMinutes: Int,
    onScanToStop: () -> Unit,
    onSnooze: () -> Unit,
    onDismissWithoutScan: (() -> Unit)?,
) {
    val onPrimary = MaterialTheme.colorScheme.onPrimary
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.primary),
    ) {
        // Decorative circles
        Box(
            Modifier
                .offset(x = 60.dp, y = (-70).dp)
                .size(300.dp)
                .clip(CircleShape)
                .background(onPrimary.copy(alpha = 0.07f)),
        )
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .offset(x = 70.dp, y = 90.dp)
                .size(220.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.inversePrimary.copy(alpha = 0.18f)),
        )

        Column(
            Modifier
                .fillMaxSize()
                .padding(horizontal = 26.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(Modifier.size(92.dp))
            Text(
                "ALARM",
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 4.sp,
                color = onPrimary.copy(alpha = 0.9f),
            )
            Text(
                (alarm?.let { "${it.timeText()} ${it.amPmText()}" } ?: ""),
                fontSize = 72.sp,
                fontWeight = FontWeight.Thin,
                letterSpacing = (-2).sp,
                color = onPrimary,
                modifier = Modifier.padding(top = 18.dp),
            )
            Text(
                alarm?.label?.takeIf { it.isNotBlank() } ?: "Time to wake up!",
                fontSize = 18.sp,
                color = onPrimary.copy(alpha = 0.9f),
                modifier = Modifier.padding(top = 8.dp),
            )

            Spacer(Modifier.weight(1f))

            if (alarm?.requireScanToStop != false) {
                ScanToStopButton(onClick = onScanToStop)
            } else if (onDismissWithoutScan != null) {
                Surface(
                    shape = RoundedCornerShape(32.dp),
                    color = MaterialTheme.colorScheme.surface,
                    onClick = onDismissWithoutScan,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        "Dismiss",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                        modifier = Modifier.padding(vertical = 20.dp),
                    )
                }
            }
            Text(
                "Snooze for $snoozeMinutes minutes",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = onPrimary.copy(alpha = 0.9f),
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onSnooze)
                    .padding(vertical = 16.dp, horizontal = 12.dp),
            )
            Spacer(Modifier.size(20.dp))
        }
    }
}

@Composable
private fun ScanToStopButton(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(32.dp),
        color = MaterialTheme.colorScheme.surface,
        shadowElevation = 12.dp,
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
    ) {
        androidx.compose.foundation.layout.Row(
            Modifier.padding(vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Spacer(Modifier.weight(1f))
            MiniCodeGlyph(isQr = false, color = MaterialTheme.colorScheme.primary)
            Text(
                "Scan to stop",
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            )
            Spacer(Modifier.weight(1f))
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun RingScanPreview() {
    QRAlarmTheme(dynamicColor = false) {
        RingScreen(
            alarm = sampleAlarm.copy(requireScanToStop = true),
            snoozeMinutes = 9,
            onScanToStop = {},
            onSnooze = {},
            onDismissWithoutScan = null,
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun RingDismissPreview() {
    QRAlarmTheme(dynamicColor = false) {
        RingScreen(
            alarm = sampleAlarm.copy(requireScanToStop = false, label = "Wake up"),
            snoozeMinutes = 9,
            onScanToStop = {},
            onSnooze = {},
            onDismissWithoutScan = {},
        )
    }
}
