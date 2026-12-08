package com.devstudent.feature.focustimeanalysis.model.format

import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object TimeFormatter {

    fun clock(value: Duration): String {
        val seconds = value.seconds.coerceAtLeast(0)
        val hours = seconds / 3600
        val minutes = seconds % 3600 / 60
        val remaining = seconds % 60
        return if (hours > 0) {
            String.format(Locale.getDefault(), "%d:%02d:%02d", hours, minutes, remaining)
        } else {
            String.format(Locale.getDefault(), "%d:%02d", minutes, remaining)
        }
    }

    fun duration(value: Duration): String {
        val minutes = value.toMinutes().coerceAtLeast(0)
        return when {
            value <= Duration.ZERO -> "0m"
            minutes == 0L -> "<1m"
            minutes < 60 -> "${minutes}m"
            minutes % 60 == 0L -> "${minutes / 60}h"
            else -> "${minutes / 60}h ${minutes % 60}m"
        }
    }

    fun time(instant: Instant, zone: ZoneId): String =
        instant.atZone(zone).format(pattern("HH:mm"))

    fun dateLong(date: LocalDate): String = date.format(pattern("EEEE, d MMM"))

    fun dateShort(date: LocalDate): String = date.format(pattern("EEE, d MMM"))

    fun dayLabel(date: LocalDate, today: LocalDate): String = when {
        date == today -> "Today"
        date == today.minusDays(1) -> "Yesterday"
        else -> dateShort(date)
    }

    fun range(start: LocalDate, endInclusive: LocalDate): String =
        "${start.format(pattern("d MMM"))} to ${endInclusive.format(pattern("d MMM"))}"

    fun month(date: LocalDate): String = date.format(pattern("MMMM yyyy"))

    private fun pattern(format: String): DateTimeFormatter =
        DateTimeFormatter.ofPattern(format, Locale.getDefault())
}
