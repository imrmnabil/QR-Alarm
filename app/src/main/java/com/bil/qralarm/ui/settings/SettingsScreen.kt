package com.bil.qralarm.ui.settings

import android.media.RingtoneManager
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil.qralarm.data.datastore.DefaultSettings
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.ui.components.GroupCard
import com.bil.qralarm.ui.components.GroupDivider
import com.bil.qralarm.ui.components.MiniCodeGlyph
import com.bil.qralarm.ui.components.QrToggle
import com.bil.qralarm.ui.components.SettingRowItem
import com.bil.qralarm.ui.components.isQrFormat
import com.bil.qralarm.ui.components.SoundPickerDialog
import com.bil.qralarm.ui.components.SoundRowTrailing
import com.bil.qralarm.ui.preview.sampleCodes
import com.bil.qralarm.ui.preview.sampleSettings
import com.bil.qralarm.ui.theme.QRAlarmTheme

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    onAddCode: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel(),
) {
    val codes by viewModel.codes.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    SettingsContent(
        codes = codes,
        settings = settings,
        onBack = onBack,
        onAddCode = onAddCode,
        onDeleteCode = viewModel::deleteCode,
        onSetSound = viewModel::setSound,
        onSetSnooze = viewModel::setSnooze,
        onSetGradualVolume = viewModel::setGradualVolume,
    )
}

@Composable
private fun SettingsContent(
    codes: List<ScanCode>,
    settings: DefaultSettings,
    onBack: () -> Unit,
    onAddCode: () -> Unit,
    onDeleteCode: (ScanCode) -> Unit,
    onSetSound: (String?) -> Unit,
    onSetSnooze: (Int) -> Unit,
    onSetGradualVolume: (Boolean) -> Unit,
) {
    val systemDefaultUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    var showSoundPicker by remember { mutableStateOf(false) }
    if (showSoundPicker) {
        SoundPickerDialog(
            currentUri = settings.defaultSoundUri,
            defaultUri = systemDefaultUri,
            onPick = { onSetSound(it); showSoundPicker = false },
            onDismiss = { showSoundPicker = false },
        )
    }

    var codePendingDelete by remember { mutableStateOf<ScanCode?>(null) }
    var showLastCodeNotice by remember { mutableStateOf(false) }
    codePendingDelete?.let { code ->
        AlertDialog(
            onDismissRequest = { codePendingDelete = null },
            title = { Text("Delete \"${code.name}\"?") },
            text = { Text("Any alarm set to scan only this code will fall back to accepting any saved code.") },
            confirmButton = {
                TextButton(onClick = { onDeleteCode(code); codePendingDelete = null }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { codePendingDelete = null }) { Text("Cancel") }
            },
        )
    }
    if (showLastCodeNotice) {
        AlertDialog(
            onDismissRequest = { showLastCodeNotice = false },
            title = { Text("Keep at least one code") },
            text = { Text("You need at least one scan code. Add another before removing this one.") },
            confirmButton = {
                TextButton(onClick = { showLastCodeNotice = false; onAddCode() }) { Text("Add code") }
            },
            dismissButton = {
                TextButton(onClick = { showLastCodeNotice = false }) { Text("Cancel") }
            },
        )
    }
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState()),
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier
                    .size(42.dp)
                    .clip(RoundedCornerShape(50))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                "Settings",
                fontSize = 24.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }

        Column(
            Modifier.padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            SectionLabel("YOUR SCAN CODES")

            // 3-wide grid via chunked rows.
            codes.chunked(3).forEachIndexed { rowIndex, rowCodes ->
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    rowCodes.forEachIndexed { colIndex, code ->
                        CodeTile(
                            code = code,
                            index = rowIndex * 3 + colIndex,
                            onRequestDelete = {
                                if (codes.size <= 1) showLastCodeNotice = true
                                else codePendingDelete = code
                            },
                            modifier = Modifier.weight(1f),
                        )
                    }
                    // pad the row so tiles keep their 1/3 width
                    repeat(3 - rowCodes.size) { Box(Modifier.weight(1f)) }
                }
            }

            DashedAddCode(onClick = onAddCode)

            SectionLabel("DEFAULTS", topPadding = 12.dp)
            GroupCard {
                SettingRowItem(
                    "Sound",
                    modifier = Modifier.clickable { showSoundPicker = true },
                ) {
                    SoundRowTrailing(
                        soundUri = settings.defaultSoundUri,
                        defaultUri = systemDefaultUri,
                    )
                }
                GroupDivider()
                SettingRowItem("Snooze length") {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Text(
                            "${settings.snoozeMinutes} min",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Stepper("–") { onSetSnooze((settings.snoozeMinutes - 1).coerceAtLeast(1)) }
                        Stepper("+") { onSetSnooze((settings.snoozeMinutes + 1).coerceAtMost(60)) }
                    }
                }
                GroupDivider()
                SettingRowItem("Gradual volume") {
                    QrToggle(settings.gradualVolume, onSetGradualVolume)
                }
            }
            Box(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun Stepper(symbol: String, onClick: () -> Unit) {
    Box(
        Modifier
            .size(36.dp)
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(symbol, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun SectionLabel(text: String, topPadding: androidx.compose.ui.unit.Dp = 2.dp) {
    Text(
        text,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.5.sp,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(top = topPadding),
    )
}

@Composable
private fun CodeTile(
    code: ScanCode,
    index: Int,
    onRequestDelete: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val (container, onContainer) = when (index % 3) {
        0 -> MaterialTheme.colorScheme.primaryContainer to MaterialTheme.colorScheme.onPrimaryContainer
        1 -> MaterialTheme.colorScheme.tertiaryContainer to MaterialTheme.colorScheme.onTertiaryContainer
        else -> MaterialTheme.colorScheme.secondaryContainer to MaterialTheme.colorScheme.onSecondaryContainer
    }
    Box(modifier) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = container,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                Modifier.padding(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(onContainer.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center,
                ) {
                    MiniCodeGlyph(isQr = isQrFormat(code.format), color = onContainer)
                }
                Text(
                    code.name,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = onContainer,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                )
            }
        }
        // Explicit delete affordance so deletion is discoverable and not an accidental gesture.
        Box(
            Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .clip(RoundedCornerShape(50))
                .background(onContainer.copy(alpha = 0.15f))
                .clickable(onClick = onRequestDelete),
            contentAlignment = Alignment.Center,
        ) {
            Text("✕", fontSize = 12.sp, color = onContainer)
        }
    }
}

@Composable
private fun DashedAddCode(onClick: () -> Unit) {
    val dashColor = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)
    val shape = RoundedCornerShape(22.dp)
    Box(
        Modifier
            .fillMaxWidth()
            .height(56.dp)
            .clip(shape)
            .drawBehind {
                drawRoundRect(
                    color = dashColor,
                    cornerRadius = CornerRadius(22.dp.toPx()),
                    style = Stroke(
                        width = 2.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(
                            floatArrayOf(10.dp.toPx(), 8.dp.toPx()),
                        ),
                    ),
                )
            }
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("+", fontSize = 24.sp, color = MaterialTheme.colorScheme.primary)
            Text(
                "Scan a new code",
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun SettingsContentPreview() {
    QRAlarmTheme(dynamicColor = false) {
        SettingsContent(
            codes = sampleCodes,
            settings = sampleSettings,
            onBack = {},
            onAddCode = {},
            onDeleteCode = {},
            onSetSound = {},
            onSetSnooze = {},
            onSetGradualVolume = {},
        )
    }
}
