package com.bil.qralarm.data.model

/**
 * A barcode/QR the user has saved and can scan to dismiss an alarm.
 * [rawValue] is the exact decoded string compared against a live scan;
 * [format] is a human label such as "QR code" or "barcode".
 */
data class ScanCode(
    val id: Long = 0,
    val name: String,
    val rawValue: String,
    val format: String,
    val createdAt: Long = System.currentTimeMillis(),
)
