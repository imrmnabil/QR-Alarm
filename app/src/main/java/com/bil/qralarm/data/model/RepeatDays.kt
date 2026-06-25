package com.bil.qralarm.data.model

import java.time.DayOfWeek

/**
 * Encodes the days an alarm repeats on as a 7-bit mask.
 * Bit index 0 = Monday ... bit index 6 = Sunday (matches [DayOfWeek.getValue] - 1).
 * A mask of 0 means the alarm is a one-shot (fires once, then disables itself).
 */
@JvmInline
value class RepeatDays(val mask: Int) {

    val isRepeating: Boolean get() = mask != 0

    operator fun contains(day: DayOfWeek): Boolean = mask and bitFor(day) != 0

    fun toggle(day: DayOfWeek): RepeatDays = RepeatDays(mask xor bitFor(day))

    fun days(): List<DayOfWeek> = DayOfWeek.entries.filter { it in this }

    companion object {
        val NONE = RepeatDays(0)
        val EVERYDAY = RepeatDays(0b1111111)
        val WEEKDAYS = RepeatDays(0b0011111)
        val WEEKENDS = RepeatDays(0b1100000)

        private fun bitFor(day: DayOfWeek): Int = 1 shl (day.value - 1)

        /** Single-letter labels Mon..Sun, in display order. */
        val LETTERS = listOf("M", "T", "W", "T", "F", "S", "S")
        val ORDER: List<DayOfWeek> = DayOfWeek.entries.toList()
    }
}
