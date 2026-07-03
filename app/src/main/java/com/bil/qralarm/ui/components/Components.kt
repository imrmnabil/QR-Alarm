package com.bil.qralarm.ui.components

import android.media.RingtoneManager
import android.net.Uri
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.model.RepeatDays
import com.bil.qralarm.ui.theme.QRAlarmTheme
import java.time.DayOfWeek
import java.time.Duration
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

private val timeFormatter = DateTimeFormatter.ofPattern("h:mm", Locale.getDefault())
private val amPmFormatter = DateTimeFormatter.ofPattern("a", Locale.getDefault())

fun Alarm.timeText(): String = time.format(timeFormatter)
fun Alarm.amPmText(): String = time.format(amPmFormatter)

/** Human "in 8h 32m" style countdown to the next trigger. */
fun countdownText(target: ZonedDateTime, now: ZonedDateTime = ZonedDateTime.now()): String {
    val duration = Duration.between(now, target)
    if (duration.isNegative) return "now"
    val totalMinutes = duration.toMinutes()
    val days = totalMinutes / (24 * 60)
    val hours = (totalMinutes % (24 * 60)) / 60
    val minutes = totalMinutes % 60
    return buildString {
        append("in ")
        if (days > 0) append("${days}d ")
        if (hours > 0) append("${hours}h ")
        append("${minutes}m")
    }.trim()
}

// ---------------------------------------------------------------------------
// QrToggle — custom pill switch matching the mockup (50x30, radius 15).
// ---------------------------------------------------------------------------
@Composable
fun QrToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    trackOn: Color = MaterialTheme.colorScheme.primary,
    thumbOn: Color = MaterialTheme.colorScheme.onPrimary,
) {
    val trackColor = if (checked) trackOn else MaterialTheme.colorScheme.surfaceVariant
    val thumbColor = if (checked) thumbOn else MaterialTheme.colorScheme.outline
    val thumbOffset by animateDpAsState(if (checked) 24.dp else 4.dp, label = "thumb")
    val outline = MaterialTheme.colorScheme.outline

    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .alpha(if (enabled) 1f else 0.4f)
            .clip(CircleShape)
            .background(trackColor)
            .then(if (!checked) Modifier.border(2.dp, outline, CircleShape) else Modifier)
            .clickable(enabled = enabled) { onCheckedChange(!checked) },
    ) {
        Box(
            Modifier
                .offset(x = thumbOffset, y = 4.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(thumbColor),
        )
    }
}

// ---------------------------------------------------------------------------
// Day selectors
// ---------------------------------------------------------------------------
/** 44dp day selectors on the edit screen (interactive); selected day is a squircle. */
@Composable
fun DayCirclesRow(
    repeatDays: RepeatDays,
    onToggle: (DayOfWeek) -> Unit,
    modifier: Modifier = Modifier,
) {
    // Center a width-capped row so the 7 cells stay grouped on wide (landscape) screens
    // instead of scattering; portrait (<= 360dp content) is unchanged.
    Box(modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Row(
            Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            RepeatDays.ORDER.forEachIndexed { index, day ->
                val active = day in repeatDays
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(if (active) RoundedCornerShape(15.dp) else CircleShape)
                        .background(
                            if (active) MaterialTheme.colorScheme.primary
                            else MaterialTheme.colorScheme.surfaceContainerHigh,
                        )
                        .clickable { onToggle(day) },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        RepeatDays.LETTERS[index],
                        style = MaterialTheme.typography.labelLarge,
                        color = if (active) MaterialTheme.colorScheme.onPrimary
                        else MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

private val SHORT_DAY_NAMES = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")

/**
 * Human label for the repeat days, e.g. "Everyday", "Mon to Fri", "Sat & Sun", "Mon Wed Fri".
 * Any run of 3+ consecutive days (in Mon..Sun order) collapses to "First to Last".
 */
fun RepeatDays.summaryText(): String {
    val selected = RepeatDays.ORDER.indices.filter { RepeatDays.ORDER[it] in this }
    return when {
        selected.isEmpty() -> "Once"
        selected.size == 7 -> "Everyday"
        mask == RepeatDays.WEEKENDS.mask -> "Sat & Sun"
        selected.size >= 3 && selected.last() - selected.first() == selected.size - 1 ->
            "${SHORT_DAY_NAMES[selected.first()]} to ${SHORT_DAY_NAMES[selected.last()]}"
        else -> selected.joinToString(" ") { SHORT_DAY_NAMES[it] }
    }
}

// ---------------------------------------------------------------------------
// GroupCard — rounded container; place GroupDivider() between rows.
// ---------------------------------------------------------------------------
@Composable
fun GroupCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(content = content)
    }
}

@Composable
fun GroupDivider() {
    Box(
        Modifier
            .fillMaxWidth()
            .height(2.dp)
            .background(MaterialTheme.colorScheme.background),
    )
}

/** A single label + trailing row for use inside [GroupCard]. */
@Composable
fun SettingRowItem(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable () -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 15.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            title,
            style = MaterialTheme.typography.bodyLarge.copy(fontWeight = FontWeight.Medium),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

/** Human-readable name of a ringtone [uriString]; "Default" when null. Memoized (getTitle does IO). */
@Composable
fun rememberRingtoneTitle(uriString: String?): String {
    val ctx = LocalContext.current
    return remember(uriString) {
        if (uriString == null) "Default"
        else runCatching {
            RingtoneManager.getRingtone(ctx, Uri.parse(uriString))?.getTitle(ctx)
        }.getOrNull() ?: "Custom"
    }
}

/**
 * Trailing content for a "Sound" settings row: the resolved tone name. When the sound is Default
 * (null), the effective default tone's name is shown in parentheses, e.g. "Default (Cesium)".
 * Resetting to Default is done from the picker's own "Default" radio entry.
 */
@Composable
fun SoundRowTrailing(soundUri: String?, defaultUri: Uri) {
    val label = if (soundUri == null) {
        "Default (${rememberRingtoneTitle(defaultUri.toString())})"
    } else {
        rememberRingtoneTitle(soundUri)
    }
    Text(label, fontSize = 13.sp, color = MaterialTheme.colorScheme.primary)
}

// ---------------------------------------------------------------------------
// DecorCircles — translucent overlapping circles on hero/ring/dismissed.
// ---------------------------------------------------------------------------
@Composable
fun DecorCircles(modifier: Modifier = Modifier, color: Color = Color.White.copy(alpha = 0.10f)) {
    Box(modifier) {
        Box(
            Modifier
                .offset(x = 210.dp, y = (-40).dp)
                .size(150.dp)
                .clip(CircleShape)
                .background(color),
        )
        Box(
            Modifier
                .offset(x = 180.dp, y = 120.dp)
                .size(96.dp)
                .clip(CircleShape)
                .background(color),
        )
    }
}

// ---------------------------------------------------------------------------
// MiniCodeGlyph — tiny barcode or QR drawn with Canvas.
// ---------------------------------------------------------------------------
@Composable
fun MiniCodeGlyph(isQr: Boolean, color: Color, modifier: Modifier = Modifier) {
    Canvas(modifier.size(if (isQr) 22.dp else 28.dp, 22.dp)) {
        if (isQr) {
            val cells = 4
            val cell = size.width / cells
            for (r in 0 until cells) for (c in 0 until cells) {
                if ((r + c) % 2 == 0) {
                    drawRect(
                        color = color,
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell),
                    )
                }
            }
        } else {
            val bar = size.width / 9f
            var i = 0
            var x = 0f
            while (x < size.width) {
                if (i % 2 == 0) {
                    drawRect(color, topLeft = Offset(x, 0f), size = Size(bar, size.height))
                }
                x += bar
                i++
            }
        }
    }
}

fun isQrFormat(format: String): Boolean = format.contains("QR", ignoreCase = true)

// ---------------------------------------------------------------------------
// ScannerOverlay — animated corner brackets + sweeping scan line drawn on top
// of a camera viewport. Shared by the add-code and dismiss-by-scan screens.
// ---------------------------------------------------------------------------
@Composable
fun ScannerOverlay(bracketColor: Color, modifier: Modifier = Modifier) {
    val transition = rememberInfiniteTransition(label = "scan")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "line",
    )
    Box(
        modifier.drawWithContent {
            drawContent()
            val cornerLen = 42.dp.toPx()
            val stroke = 5.dp.toPx()
            val inset = 16.dp.toPx()
            val w = size.width
            val h = size.height
            // top-left
            drawLine(bracketColor, Offset(inset, inset), Offset(inset + cornerLen, inset), stroke)
            drawLine(bracketColor, Offset(inset, inset), Offset(inset, inset + cornerLen), stroke)
            // top-right
            drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset - cornerLen, inset), stroke)
            drawLine(bracketColor, Offset(w - inset, inset), Offset(w - inset, inset + cornerLen), stroke)
            // bottom-left
            drawLine(bracketColor, Offset(inset, h - inset), Offset(inset + cornerLen, h - inset), stroke)
            drawLine(bracketColor, Offset(inset, h - inset), Offset(inset, h - inset - cornerLen), stroke)
            // bottom-right
            drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset - cornerLen, h - inset), stroke)
            drawLine(bracketColor, Offset(w - inset, h - inset), Offset(w - inset, h - inset - cornerLen), stroke)
            // scan line
            val y = inset + (h - 2 * inset) * progress
            drawLine(bracketColor, Offset(inset, y), Offset(w - inset, y), 3.dp.toPx())
        },
    )
}

// ---------------------------------------------------------------------------
// Previews
// ---------------------------------------------------------------------------

@Preview(showBackground = true)
@Composable
fun QrTogglePreview() {
    QRAlarmTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            QrToggle(checked = true, onCheckedChange = {})
            QrToggle(checked = false, onCheckedChange = {})
        }
    }
}

@Preview(showBackground = true)
@Composable
fun DayCirclesRowPreview() {
    QRAlarmTheme {
        DayCirclesRow(
            repeatDays = RepeatDays.WEEKDAYS,
            onToggle = {},
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun GroupCardPreview() {
    QRAlarmTheme {
        GroupCard(modifier = Modifier.padding(16.dp)) {
            SettingRowItem(title = "Item 1", trailing = { QrToggle(checked = true, onCheckedChange = {}) })
            GroupDivider()
            SettingRowItem(title = "Item 2", trailing = { QrToggle(checked = false, onCheckedChange = {}) })
        }
    }
}

@Preview(showBackground = true)
@Composable
fun GroupDividerPreview() {
    QRAlarmTheme {
        Column(Modifier.fillMaxWidth().padding(16.dp)) {
            Text("Above Divider")
            GroupDivider()
            Text("Below Divider")
        }
    }
}

@Preview(showBackground = true)
@Composable
fun SettingRowItemPreview() {
    QRAlarmTheme {
        SettingRowItem(
            title = "Notification Tone",
            trailing = { Text("Default", color = MaterialTheme.colorScheme.primary) },
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Preview(showBackground = true)
@Composable
fun DecorCirclesPreview() {
    QRAlarmTheme {
        Box(
            Modifier
                .size(300.dp)
                .background(MaterialTheme.colorScheme.primary)
        ) {
            DecorCircles()
        }
    }
}

@Preview(showBackground = true)
@Composable
fun MiniCodeGlyphPreview() {
    QRAlarmTheme {
        Row(Modifier.padding(16.dp), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
            MiniCodeGlyph(isQr = true, color = MaterialTheme.colorScheme.primary)
            MiniCodeGlyph(isQr = false, color = MaterialTheme.colorScheme.primary)
        }
    }
}
