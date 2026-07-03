package com.bil.qralarm.ui.alarmedit

import android.content.res.Configuration
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.TimePickerLayoutType
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil.qralarm.data.model.ScanCode
import com.bil.qralarm.ui.components.DayCirclesRow
import com.bil.qralarm.ui.components.GroupCard
import com.bil.qralarm.ui.components.GroupDivider
import com.bil.qralarm.ui.components.MiniCodeGlyph
import com.bil.qralarm.ui.components.QrToggle
import com.bil.qralarm.ui.components.SettingRowItem
import com.bil.qralarm.ui.components.SoundPickerDialog
import com.bil.qralarm.ui.components.SoundRowTrailing
import com.bil.qralarm.ui.components.isQrFormat
import com.bil.qralarm.ui.preview.sampleAlarm
import com.bil.qralarm.ui.preview.sampleCodes
import com.bil.qralarm.ui.theme.QRAlarmTheme
import java.time.DayOfWeek

@Composable
fun AddEditAlarmScreen(
    onClose: () -> Unit,
    viewModel: AddEditAlarmViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val codes by viewModel.savedCodes.collectAsStateWithLifecycle()
    val current = state ?: return

    AlarmEditContent(
        state = current,
        codes = codes,
        onClose = onClose,
        onDelete = { viewModel.delete(onClose) },
        onTimeChange = viewModel::setTime,
        onToggleDay = viewModel::toggleDay,
        onSetSound = viewModel::setSound,
        onSetLabel = viewModel::setLabel,
        onSetVibrate = viewModel::setVibrate,
        onSetRequireScan = viewModel::setRequireScan,
        onSetRequiredCode = viewModel::setRequiredCode,
        onSave = { viewModel.save(onClose) },
    )
}

@Composable
private fun AlarmEditContent(
    state: AlarmEditState,
    codes: List<ScanCode>,
    onClose: () -> Unit,
    onDelete: () -> Unit,
    onTimeChange: (Int, Int) -> Unit,
    onToggleDay: (DayOfWeek) -> Unit,
    onSetSound: (String?) -> Unit,
    onSetLabel: (String) -> Unit,
    onSetVibrate: (Boolean) -> Unit,
    onSetRequireScan: (Boolean) -> Unit,
    onSetRequiredCode: (Long?) -> Unit,
    onSave: () -> Unit,
) {
    val current = state
    val alarm = current.alarm

    var showTimePicker by remember { mutableStateOf(false) }
    if (showTimePicker) {
        TimePickerDialog(
            initialHour = alarm.hour,
            initialMinute = alarm.minute,
            onConfirm = { h, m ->
                onTimeChange(h, m)
                showTimePicker = false
            },
            onDismiss = { showTimePicker = false },
        )
    }

    val defaultSoundUri = current.defaultSoundUri?.let(Uri::parse)
        ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    var showSoundPicker by remember { mutableStateOf(false) }
    if (showSoundPicker) {
        SoundPickerDialog(
            currentUri = alarm.soundUri,
            defaultUri = defaultSoundUri,
            onPick = { onSetSound(it); showSoundPicker = false },
            onDismiss = { showSoundPicker = false },
        )
    }

    var showDeleteConfirm by remember { mutableStateOf(false) }
    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete alarm?") },
            text = { Text("This alarm will be permanently deleted.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteConfirm = false
                    onDelete()
                }) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .statusBarsPadding(),
    ) {
        // Header (fixed)
        Row(
            Modifier.padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            CircleIconButton(onClick = onClose) {
                Icon(
                    Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            Text(
                if (current.isNew) "New alarm" else "Edit alarm",
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                modifier = Modifier.weight(1f),
            )
            val compactPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp)
            if (!current.isNew) {
                FilledTonalButton(
                    onClick = { showDeleteConfirm = true },
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer,
                        contentColor = MaterialTheme.colorScheme.onErrorContainer,
                    ),
                    contentPadding = compactPadding,
                ) {
                    Text("Delete")
                }
            }
            FilledTonalButton(
                onClick = onSave,
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                ),
                contentPadding = compactPadding,
            ) {
                Text("Save")
            }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TimeDisplay(
                    hour = alarm.hour,
                    minute = alarm.minute,
                    onClick = { showTimePicker = true },
                    modifier = Modifier.weight(1f),
                )
                EditButton(onClick = { showTimePicker = true })
            }

            DayCirclesRow(repeatDays = alarm.repeatDays, onToggle = onToggleDay)

            // Label row
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(horizontal = 18.dp, vertical = 15.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicTextField(
                        value = alarm.label,
                        onValueChange = onSetLabel,
                        singleLine = true,
                        textStyle = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface,
                        ),
                        cursorBrush = androidx.compose.ui.graphics.SolidColor(MaterialTheme.colorScheme.primary),
                        decorationBox = { inner ->
                            if (alarm.label.isEmpty()) {
                                Text(
                                    "Label",
                                    fontSize = 15.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            inner()
                        },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            // Sound / Snooze / Gradual volume / Vibration group
            GroupCard {
                SettingRowItem(
                    "Sound",
                    modifier = Modifier.clickable { showSoundPicker = true },
                ) {
                    SoundRowTrailing(
                        soundUri = alarm.soundUri,
                        defaultUri = defaultSoundUri,
                    )
                }
                GroupDivider()
                SettingRowItem("Vibration") {
                    QrToggle(alarm.vibrate, onSetVibrate)
                }
            }

            // Require scan card (purple). Scanning can only be required once at least one code
            // is saved — otherwise no scan could ever match and the alarm couldn't be dismissed.
            val canRequireScan = codes.isNotEmpty()
            Surface(
                shape = RoundedCornerShape(26.dp),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    Modifier.padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            Icons.Filled.QrCodeScanner,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                    Column(Modifier.weight(1f)) {
                        Text(
                            "Require scan to stop",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                        Text(
                            if (canRequireScan) "Scan any saved code · ${codes.size} saved"
                            else "Add a scan code first to enable",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.85f),
                        )
                    }
                    QrToggle(
                        checked = alarm.requireScanToStop && canRequireScan,
                        onCheckedChange = onSetRequireScan,
                        enabled = canRequireScan,
                        trackOn = MaterialTheme.colorScheme.onPrimary,
                        thumbOn = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            if (alarm.requireScanToStop && codes.isNotEmpty()) {
                Text(
                    "CODE TO SCAN",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                CodeGrid(
                    codes = codes,
                    selectedId = alarm.requiredCodeId,
                    onSelect = onSetRequiredCode,
                )
            }
        }
    }
}

// Big time with a small AM/PM suffix; tap to open the picker dialog.
@Composable
private fun TimeDisplay(
    hour: Int,
    minute: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val isPm = hour >= 12
    val hour12 = ((hour + 11) % 12) + 1
    Row(
        modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Text(
            "%d:%02d".format(hour12, minute),
            style = MaterialTheme.typography.displayLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
        Text(
            if (isPm) "PM" else "AM",
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 14.dp),
        )
    }
}

@Composable
private fun EditButton(onClick: () -> Unit) {
    FilledTonalButton(onClick = { onClick() }) {
        Text("Edit")
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TimePickerDialog(
    initialHour: Int,
    initialMinute: Int,
    onConfirm: (Int, Int) -> Unit,
    onDismiss: () -> Unit,
) {
    val timeState = rememberTimePickerState(
        initialHour = initialHour,
        initialMinute = initialMinute,
        is24Hour = false,
    )
    val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = if (landscape) 8.dp else 16.dp)
                .widthIn(max = 560.dp),
        ) {
            Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 24.dp, vertical = if (landscape) 14.dp else 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Header is redundant in landscape where the dial+input already fill the height.
                if (!landscape) {
                    Text(
                        "Select time",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 20.dp),
                    )
                }
                TimePicker(
                    state = timeState,
                    layoutType = if (landscape) TimePickerLayoutType.Horizontal
                    else TimePickerLayoutType.Vertical,
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = onDismiss) { Text("Cancel") }
                    TextButton(onClick = { onConfirm(timeState.hour, timeState.minute) }) {
                        Text("OK")
                    }
                }
            }
        }
    }
}

@Composable
private fun CircleIconButton(onClick: () -> Unit, content: @Composable () -> Unit) {
    Box(
        Modifier
            .size(42.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) { content() }
}

@Composable
private fun CodeGrid(
    codes: List<ScanCode>,
    selectedId: Long?,
    onSelect: (Long?) -> Unit,
) {
    // Leading null = the "Any saved code" tile.
    val entries: List<ScanCode?> = listOf<ScanCode?>(null) + codes
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        entries.chunked(3).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                row.forEach { code ->
                    SelectableCodeTile(
                        code = code,
                        selected = if (code == null) selectedId == null else selectedId == code.id,
                        onClick = { onSelect(code?.id) },
                        modifier = Modifier.weight(1f),
                    )
                }
                repeat(3 - row.size) { Box(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun SelectableCodeTile(
    code: ScanCode?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val container = if (selected) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceContainerHigh
    val onContainer = if (selected) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = container,
        border = if (selected) BorderStroke(2.dp, MaterialTheme.colorScheme.primary) else null,
        onClick = onClick,
        modifier = modifier,
    ) {
        Column(
            Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(onContainer.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center,
            ) {
                if (code == null) {
                    Icon(
                        Icons.Filled.QrCodeScanner,
                        contentDescription = null,
                        tint = onContainer,
                    )
                } else {
                    MiniCodeGlyph(isQr = isQrFormat(code.format), color = onContainer)
                }
            }
            Text(
                code?.name ?: "Any code",
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = onContainer,
                textAlign = TextAlign.Center,
                maxLines = 1,
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 900)
@Composable
private fun AlarmEditContentPreview() {
    QRAlarmTheme(dynamicColor = false) {
        AlarmEditContent(
            state = AlarmEditState(alarm = sampleAlarm, isNew = false, defaultSoundUri = null),
            codes = sampleCodes,
            onClose = {},
            onDelete = {},
            onTimeChange = { _, _ -> },
            onToggleDay = {},
            onSetSound = {},
            onSetLabel = {},
            onSetVibrate = {},
            onSetRequireScan = {},
            onSetRequiredCode = {},
            onSave = {},
        )
    }
}
