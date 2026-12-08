package com.devstudent.feature.focustimeanalysis.model.analysis

import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters

enum class AnalysisPeriod(val label: String, val noun: String) {
    WEEK("This week", "week"),
    MONTH("This month", "month");

    fun rangeFor(today: LocalDate): ClosedRange<LocalDate> = when (this) {
        WEEK -> today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))..today
        MONTH -> today.withDayOfMonth(1)..today
    }
}
