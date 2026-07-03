package com.bil.qralarm.ui.components

import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** One selectable alarm tone: a display [title] and its content [uri]. */
data class AlarmTone(val title: String, val uri: String)

/** Loads the device's alarm tones off the main thread (the cursor query touches storage). */
@Composable
fun rememberAlarmTones(): List<AlarmTone> {
    val context = LocalContext.current
    val tones by produceState(initialValue = emptyList<AlarmTone>(), context) {
        value = withContext(Dispatchers.IO) {
            val manager = RingtoneManager(context).apply { setType(RingtoneManager.TYPE_ALARM) }
            buildList {
                val cursor = manager.cursor
                while (cursor.moveToNext()) {
                    val pos = cursor.position
                    val title = cursor.getString(RingtoneManager.TITLE_COLUMN_INDEX)
                    add(AlarmTone(title, manager.getRingtoneUri(pos).toString()))
                }
            }
        }
    }
    return tones
}

/**
 * In-app alarm-sound picker. Lists "Default" (maps to null) plus every device alarm tone as a
 * radio list; tapping a row previews it at alarm volume. [defaultUri] is the effective default
 * used to preview the "Default" row. [onPick] receives null for Default or the tone's uri string.
 */
@Composable
fun SoundPickerDialog(
    currentUri: String?,
    defaultUri: Uri,
    onPick: (String?) -> Unit,
    onDismiss: () -> Unit,
) {
    val context = LocalContext.current
    val tones = rememberAlarmTones()
    val defaultTitle = rememberRingtoneTitle(defaultUri.toString())
    var selected by remember { mutableStateOf(currentUri) }

    // A single reused Ringtone for previews; stopped before starting another and on dispose.
    var ringtone by remember { mutableStateOf<Ringtone?>(null) }
    fun stopPreview() {
        ringtone?.stop()
        ringtone = null
    }
    fun preview(uri: Uri) {
        stopPreview()
        ringtone = RingtoneManager.getRingtone(context, uri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                .build()
            play()
        }
    }
    DisposableEffect(Unit) { onDispose { stopPreview() } }

    val maxListHeight = (LocalConfiguration.current.screenHeightDp * 0.6f).dp

    Dialog(
        onDismissRequest = { stopPreview(); onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            modifier = Modifier
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 560.dp),
        ) {
            Column(Modifier.padding(vertical = 20.dp)) {
                Text(
                    "Alarm sound",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(start = 24.dp, end = 24.dp, bottom = 12.dp),
                )
                LazyColumn(Modifier.heightIn(max = maxListHeight)) {
                    item {
                        ToneRow(
                            title = "Default ($defaultTitle)",
                            selected = selected == null,
                            onClick = { selected = null; preview(defaultUri) },
                        )
                    }
                    items(tones, key = { it.uri }) { tone ->
                        ToneRow(
                            title = tone.title,
                            selected = selected == tone.uri,
                            onClick = { selected = tone.uri; preview(Uri.parse(tone.uri)) },
                        )
                    }
                }
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp, end = 12.dp),
                    horizontalArrangement = Arrangement.End,
                ) {
                    TextButton(onClick = { stopPreview(); onDismiss() }) { Text("Cancel") }
                    TextButton(onClick = { stopPreview(); onPick(selected) }) { Text("OK") }
                }
            }
        }
    }
}

@Composable
private fun ToneRow(title: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurface,
        )
    }
}
