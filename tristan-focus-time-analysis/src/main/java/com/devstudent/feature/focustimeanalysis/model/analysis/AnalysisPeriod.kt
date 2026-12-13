package com.devstudent.feature.focustimeanalysis.model.analysis

import java.time.LocalDate

enum class AnalysisPeriod(val label: String, val noun: String) {
    WEEK("Last 7 days", "in the last 7 days"),
    MONTH("This month", "this month");

    fun rangeFor(today: LocalDate): ClosedRange<LocalDate> = when (this) {
        WEEK -> today.minusDays(6)..today
        MONTH -> today.withDayOfMonth(1)..today
    }
}
