package com.devstudent.feature.focustimeanalysis.model.analysis

import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.DayOfWeek
import java.time.Duration
import java.time.LocalDate

data class DayTotal(val date: LocalDate, val duration: Duration)

data class WeekTotal(val start: LocalDate, val duration: Duration)

data class WeekdayTotal(val dayOfWeek: DayOfWeek, val average: Duration)

data class ActivityTotal(val title: String, val duration: Duration)

data class TimeOfDayTotal(val timeOfDay: TimeOfDay, val duration: Duration)

data class SessionTotal(val session: Session, val duration: Duration)

data class InsightsReport(
    val total: Duration,
    val weekTotal: Duration,
    val monthTotal: Duration,
    val dailyAverage: Duration,
    val daysElapsed: Int,
    val activeDays: Int,
    val sessionCount: Int,
    val currentStreak: Int,
    val longestSession: SessionTotal?,
    val bestDay: DayTotal?,
    val busiestWeekday: WeekdayTotal?,
    val topTimeOfDay: TimeOfDayTotal?,
    val topActivity: ActivityTotal?,
    val dailySeries: List<DayTotal>,
    val weeklySeries: List<WeekTotal>,
    val movingAverage: List<DayAverage> = emptyList(),
    val pickups: Int = 0,
    val pickupsPerHour: Double = 0.0,
) {
    val latestMovingAverage: Duration?
        get() = movingAverage.lastOrNull()?.average
}
