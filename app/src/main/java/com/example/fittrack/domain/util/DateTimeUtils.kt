package com.example.fittrack.domain.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.temporal.WeekFields
import java.util.Locale

object DateTimeUtils {
    private val zone: ZoneId get() = ZoneId.systemDefault()
    private val dateFormatter = DateTimeFormatter.ofPattern("EEE, d MMM", Locale.getDefault())
    private val shortDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
    private val dayLetterFormatter = DateTimeFormatter.ofPattern("EEE", Locale.getDefault())
    private val timeFormatter = DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault())
    private val dateTimeFormatter = DateTimeFormatter.ofPattern("d MMM yyyy · hh:mm a", Locale.getDefault())

    fun startOfDayMillis(date: LocalDate = LocalDate.now()): Long =
        date.atStartOfDay(zone).toInstant().toEpochMilli()

    fun endOfDayMillis(date: LocalDate = LocalDate.now()): Long =
        date.plusDays(1).atStartOfDay(zone).toInstant().toEpochMilli() - 1L

    fun startOfWeekMillis(date: LocalDate = LocalDate.now()): Long {
        val firstDay = WeekFields.of(Locale.getDefault()).firstDayOfWeek
        var d = date
        while (d.dayOfWeek != firstDay) d = d.minusDays(1)
        return startOfDayMillis(d)
    }

    fun startOfMonthMillis(date: LocalDate = LocalDate.now()): Long =
        startOfDayMillis(date.withDayOfMonth(1))

    fun toLocalDate(millis: Long): LocalDate =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDate()

    fun toLocalDateTime(millis: Long): LocalDateTime =
        Instant.ofEpochMilli(millis).atZone(zone).toLocalDateTime()

    fun formatDate(millis: Long): String = toLocalDate(millis).format(dateFormatter)
    fun formatDate(date: LocalDate): String = when (date) {
        LocalDate.now() -> "Today, ${date.format(shortDateFormatter)}"
        LocalDate.now().minusDays(1) -> "Yesterday, ${date.format(shortDateFormatter)}"
        else -> date.format(dateFormatter)
    }

    fun formatShortDate(millis: Long): String = toLocalDate(millis).format(shortDateFormatter)
    fun formatDayLabel(date: LocalDate): String = date.format(dayLetterFormatter).take(3)
    fun formatTime(millis: Long): String = toLocalDateTime(millis).format(timeFormatter)
    fun formatDateTime(millis: Long): String = toLocalDateTime(millis).format(dateTimeFormatter)

    fun formatHourMinute(hour: Int, minute: Int): String {
        val amPm = if (hour < 12) "AM" else "PM"
        val displayHour = when {
            hour == 0 -> 12
            hour > 12 -> hour - 12
            else -> hour
        }
        return String.format(Locale.getDefault(), "%d:%02d %s", displayHour, minute, amPm)
    }
}
