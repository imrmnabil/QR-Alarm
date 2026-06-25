package com.bil.qralarm.ui.navigation

/** Navigation destinations for the main (non-ringing) app. */
object Routes {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val ADD_SCAN_CODE = "scan_code"

    const val ALARM_ID_ARG = "alarmId"
    const val NEW_ALARM_ID = -1L
    private const val ALARM_EDIT_BASE = "alarm_edit"
    const val ALARM_EDIT = "$ALARM_EDIT_BASE?$ALARM_ID_ARG={$ALARM_ID_ARG}"

    fun alarmEdit(alarmId: Long = NEW_ALARM_ID) = "$ALARM_EDIT_BASE?$ALARM_ID_ARG=$alarmId"
}
