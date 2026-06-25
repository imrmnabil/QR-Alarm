package com.bil.qralarm.ui.preview

import com.bil.qralarm.data.datastore.DefaultSettings
import com.bil.qralarm.data.model.Alarm
import com.bil.qralarm.data.model.RepeatDays
import com.bil.qralarm.data.model.ScanCode

/**
 * Sample domain data used only by `@Preview` composables so screens render with
 * realistic content in the IDE without a ViewModel. Keep these stable and cheap.
 */

internal val sampleCodes = listOf(
    ScanCode(id = 1, name = "Bathroom", rawValue = "qr-bathroom", format = "QR code"),
    ScanCode(id = 2, name = "Toothpaste", rawValue = "0123456789012", format = "barcode"),
    ScanCode(id = 3, name = "Fridge", rawValue = "qr-fridge", format = "QR code"),
    ScanCode(id = 4, name = "Front door", rawValue = "qr-door", format = "QR code"),
)

internal val sampleAlarms = listOf(
    Alarm(
        id = 1,
        hour = 6,
        minute = 30,
        label = "Morning run",
        repeatDays = RepeatDays.WEEKDAYS,
        requireScanToStop = true,
    ),
    Alarm(
        id = 2,
        hour = 9,
        minute = 0,
        label = "Team standup",
        repeatDays = RepeatDays.WEEKDAYS,
        enabled = false,
        requireScanToStop = false,
    ),
    Alarm(
        id = 3,
        hour = 22,
        minute = 15,
        label = "Wind down",
        repeatDays = RepeatDays.EVERYDAY,
    ),
)

internal val sampleAlarm: Alarm = sampleAlarms.first()

internal val sampleSettings = DefaultSettings(snoozeMinutes = 9, gradualVolume = true, vibrate = true)
