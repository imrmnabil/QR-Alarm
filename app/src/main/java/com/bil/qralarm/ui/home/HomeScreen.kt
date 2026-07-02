package com.bil.qralarm.ui.home

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.ui.components.MiniCodeGlyph
import com.bil.qralarm.ui.components.QrToggle
import com.bil.qralarm.ui.components.amPmText
import com.bil.qralarm.ui.components.countdownText
import com.bil.qralarm.ui.components.summaryText
import com.bil.qralarm.ui.components.timeText
import com.bil.qralarm.ui.preview.sampleAlarms
import com.bil.qralarm.ui.theme.QRAlarmTheme
import kotlinx.coroutines.delay
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun HomeScreen(
    onAddAlarm: () -> Unit,
    onEditAlarm: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    viewModel: HomeViewModel = hiltViewModel(),
) {
    val alarms by viewModel.alarms.collectAsStateWithLifecycle()
    HomeContent(
        alarms = alarms,
        onAddAlarm = onAddAlarm,
        onEditAlarm = onEditAlarm,
        onOpenSettings = onOpenSettings,
        onToggle = viewModel::setEnabled,
    )
}

@Composable
private fun HomeContent(
    alarms: List<Alarm>,
    onAddAlarm: () -> Unit,
    onEditAlarm: (Long) -> Unit,
    onOpenSettings: () -> Unit,
    onToggle: (Alarm, Boolean) -> Unit,
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .systemBarsPadding(),
    ) {
        val nextAlarm = alarms.filter { it.enabled }.minByOrNull { it.nextTrigger() }
        val landscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE
        LazyVerticalGrid(
            columns = GridCells.Fixed(if (landscape) 2 else 1),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 16.dp, bottom = 120.dp, start = 16.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            item(span = { GridItemSpan(maxLineSpan) }) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(start = 8.dp, top = 24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        greeting(),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                    )
                    Box(
                        Modifier
                            .clip(CircleShape)
                            .clickable(onClick = onOpenSettings)
                            .padding(12.dp),
                    ) {
                        Icon(
                            Icons.Outlined.Settings,
                            contentDescription = "Settings",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            if (nextAlarm != null) {
                item(span = { GridItemSpan(maxLineSpan) }) { NextAlarmHero(nextAlarm) }
            }
            if (alarms.isEmpty()) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        "No alarms yet. Tap “Add alarm” to create one.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(8.dp),
                    )
                }
            }
            items(alarms, key = { it.id }) { alarm ->
                AlarmCard(
                    alarm = alarm,
                    onToggle = { onToggle(alarm, it) },
                    onClick = { onEditAlarm(alarm.id) },
                )
            }
        }

        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .padding(
                    bottom = 28.dp,
                    end = 16.dp
                    ),
        ) {
            AddAlarmPill(onClick = onAddAlarm)
        }
    }
}

@Composable
private fun NextAlarmHero(next: Alarm, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(30.dp),
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier.fillMaxWidth(),
    ) {
        Box {
            val circle = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.12f)
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 34.dp, y = (-34).dp)
                    .size(130.dp)
                    .clip(CircleShape)
                    .background(circle),
            )
            Box(
                Modifier
                    .align(Alignment.BottomEnd)
                    .offset(x = (-26).dp, y = 44.dp)
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.10f)),
            )
            Column(Modifier.padding(22.dp)) {
                Text(
                    "NEXT ALARM",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 2.sp,
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.9f),
                )
                Row(verticalAlignment = Alignment.Bottom, modifier = Modifier.padding(top = 6.dp)) {
                    Text(
                        next.timeText(),
                        style = MaterialTheme.typography.displayMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Text(
                        " ${next.amPmText()}",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        modifier = Modifier.padding(bottom = 6.dp),
                    )
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.18f),
                    modifier = Modifier.padding(top = 12.dp),
                ) {
                    Row(
                        Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                    ) {
                        if (next.requireScanToStop) {
                            MiniCodeGlyph(isQr = false, color = MaterialTheme.colorScheme.onPrimary)
                        }
                        Text(
                            countdownText(next.nextTrigger()) +
                                if (next.requireScanToStop) " · scan to stop" else "",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onPrimary,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AlarmCard(
    alarm: Alarm,
    onToggle: (Boolean) -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val enabled = alarm.enabled
    val container = if (enabled) MaterialTheme.colorScheme.primaryContainer
    else MaterialTheme.colorScheme.surfaceVariant
    val onContainer = if (enabled) MaterialTheme.colorScheme.onPrimaryContainer
    else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = container.copy(alpha = if (enabled) 1f else 0.6f),
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            Modifier.padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        alarm.timeText(),
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Thin,
                        color = onContainer,
                    )
                    Text(
                        " ${alarm.amPmText()}",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = onContainer,
                        modifier = Modifier.padding(bottom = 4.dp),
                    )
                }
                if (alarm.label.isNotBlank()) {
                    Text(
                        alarm.label,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = onContainer,
                        modifier = Modifier.padding(top = 5.dp),
                    )
                }
                if (alarm.repeatDays.isRepeating) {
                    Text(
                        alarm.repeatDays.summaryText(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        color = onContainer,
                        modifier = Modifier.padding(top = 9.dp),
                    )
                }
            }
            QrToggle(checked = enabled, onCheckedChange = onToggle)
        }
    }
}

@Composable
private fun AddAlarmPill(onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.primary,
        shadowElevation = 10.dp,
        onClick = onClick,
    ) {
        Row(
            Modifier.padding(horizontal = 22.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp),
        ) {
            Icon(
                Icons.Filled.Add,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
            )
            Text(
                "Add alarm",
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onPrimary,
            )
        }
    }
}

@Composable
private fun greeting(): String {
    val hour by produceState(initialValue = LocalTime.now().hour) {
        while (true) {
            value = LocalTime.now().hour
            delay(60_000)
        }
    }
    val name = "" // could be personalized later
    val part = when (hour) {
        in 5..11 -> "Good morning"
        in 12..16 -> "Good afternoon"
        in 17..21 -> "Good evening"
        else -> "Good night"
    }
    return if (name.isBlank()) part else "$part, $name"
}

@Suppress("unused")
private val clockFormatter = DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun HomeContentPreview() {
    QRAlarmTheme(dynamicColor = false) {
        HomeContent(
            alarms = sampleAlarms,
            onAddAlarm = {},
            onEditAlarm = {},
            onOpenSettings = {},
            onToggle = { _, _ -> },
        )
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun HomeContentEmptyPreview() {
    QRAlarmTheme(dynamicColor = false) {
        HomeContent(
            alarms = emptyList(),
            onAddAlarm = {},
            onEditAlarm = {},
            onOpenSettings = {},
            onToggle = { _, _ -> },
        )
    }
}
