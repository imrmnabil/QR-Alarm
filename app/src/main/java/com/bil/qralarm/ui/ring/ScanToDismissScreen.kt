package com.bil.qralarm.ui.ring

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.scanner.CameraScanner
import com.bil.qralarm.ui.components.MiniCodeGlyph
import com.bil.qralarm.ui.components.ScannerOverlay
import com.bil.qralarm.ui.components.isQrFormat
import com.bil.qralarm.ui.permissions.CameraPermissionGate
import com.bil.qralarm.ui.preview.sampleCodes
import com.bil.qralarm.ui.theme.QRAlarmTheme

internal val ScanDark = Color(0xFF15131A)

@Composable
fun ScanToDismissScreen(
    alarm: Alarm?,
    codes: List<ScanCode>,
    onVerify: (String, (Boolean) -> Unit) -> Unit,
    onMatched: () -> Unit,
    onSnooze: () -> Unit,
    onBack: () -> Unit,
) {
    var checking by remember { mutableStateOf(false) }
    var lastValue by remember { mutableStateOf<String?>(null) }
    var error by remember { mutableStateOf(false) }

    ScanToDismissContent(
        codes = codes,
        error = error,
        onSnooze = onSnooze,
        onBack = onBack,
        viewfinder = {
            CameraPermissionGate(rationale = "Camera access is needed to scan and stop the alarm.") {
                CameraScanner(
                    onScanned = onScanned@{ scanned ->
                        if (checking || scanned.rawValue == lastValue) return@onScanned
                        checking = true
                        lastValue = scanned.rawValue
                        onVerify(scanned.rawValue) { matched ->
                            checking = false
                            if (matched) onMatched() else error = true
                        }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
        },
    )
}

/** Stateless chrome for the scan-to-dismiss screen. [viewfinder] hosts the live camera. */
@Composable
private fun ScanToDismissContent(
    codes: List<ScanCode>,
    error: Boolean,
    onSnooze: () -> Unit,
    onBack: () -> Unit,
    viewfinder: @Composable () -> Unit,
) {
    val bracket = MaterialTheme.colorScheme.inversePrimary

    Column(
        Modifier
            .fillMaxSize()
            .background(ScanDark),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Header
        Row(
            Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 24.dp, top = 54.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                "Scan to wake up",
                fontSize = 17.sp,
                fontWeight = FontWeight.Medium,
                color = Color.White,
                modifier = Modifier.weight(1f),
            )
            Box(
                Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.14f))
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Text("✕", color = Color.White, fontSize = 16.sp)
            }
        }

        Spacer(Modifier.weight(1f))

        // Camera viewport with corner brackets + scan line
        Box(
            Modifier
                .size(230.dp)
                .clip(RoundedCornerShape(40.dp)),
            contentAlignment = Alignment.Center,
        ) {
            viewfinder()
            ScannerOverlay(bracketColor = bracket, modifier = Modifier.fillMaxSize())
        }

        if (error) {
            Text(
                "That code doesn’t match. Try another.",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 28.dp, start = 32.dp, end = 32.dp),
            )
        } else {
            Text(
                buildAnnotatedString {
                    append("Scan ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = bracket)) {
                        append("any of your saved codes")
                    }
                    append(" to stop the alarm")
                },
                fontSize = 15.sp,
                color = Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 28.dp, start = 32.dp, end = 32.dp),
            )
        }

        // Saved-code chips
        Row(
            Modifier.padding(top = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            codes.take(2).forEach { code ->
                Row(
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(start = 7.dp, end = 12.dp, top = 7.dp, bottom = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp),
                ) {
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(Color.White),
                        contentAlignment = Alignment.Center,
                    ) {
                        MiniCodeGlyph(isQr = isQrFormat(code.format), color = ScanDark)
                    }
                    Text(code.name, fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
                }
            }
            if (codes.size > 2) {
                Box(
                    Modifier
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.12f))
                        .padding(horizontal = 11.dp, vertical = 7.dp),
                ) {
                    Text("+${codes.size - 2}", fontSize = 12.sp, fontWeight = FontWeight.Medium, color = Color.White)
                }
            }
        }

        Spacer(Modifier.weight(1f))

        Box(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 26.dp, vertical = 32.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(Color.White.copy(alpha = 0.14f))
                .clickable(onClick = onSnooze)
                .padding(vertical = 18.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text("Can’t scan? Snooze", fontSize = 15.sp, fontWeight = FontWeight.Medium, color = Color.White)
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun ScanToDismissPreview() {
    QRAlarmTheme(dynamicColor = false) {
        ScanToDismissContent(
            codes = sampleCodes,
            error = false,
            onSnooze = {},
            onBack = {},
            viewfinder = { Box(Modifier.fillMaxSize().background(ScanDark)) },
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun ScanToDismissErrorPreview() {
    QRAlarmTheme(dynamicColor = false) {
        ScanToDismissContent(
            codes = sampleCodes,
            error = true,
            onSnooze = {},
            onBack = {},
            viewfinder = { Box(Modifier.fillMaxSize().background(ScanDark)) },
        )
    }
}
