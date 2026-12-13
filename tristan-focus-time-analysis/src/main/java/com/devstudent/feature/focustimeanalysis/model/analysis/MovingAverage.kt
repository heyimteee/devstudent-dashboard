package com.devstudent.feature.focustimeanalysis.model.analysis

import java.time.Duration
import java.time.LocalDate

data class DayAverage(val date: LocalDate, val average: Duration)

fun movingAverage(
    totalsByDate: Map<LocalDate, Duration>,
    days: List<LocalDate>,
    window: Int = 7,
): List<DayAverage> {
    val effectiveWindow = window.coerceAtLeast(1)
    return days.map { day ->
        var sum = Duration.ZERO
        var cursor = day.minusDays((effectiveWindow - 1).toLong())
        while (!cursor.isAfter(day)) {
            sum += totalsByDate[cursor] ?: Duration.ZERO
            cursor = cursor.plusDays(1)
        }
        DayAverage(day, sum.dividedBy(effectiveWindow.toLong()))
    }
}
