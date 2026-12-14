package com.devstudent.feature.focustimeanalysis.viewmodel

import com.devstudent.feature.focustimeanalysis.model.Session
import com.devstudent.feature.focustimeanalysis.model.analysis.DayTotal
import com.devstudent.feature.focustimeanalysis.model.sensor.PhonePosture
import java.time.Duration
import java.time.LocalDate
import java.time.ZoneId

data class HistoryEntry(val session: Session, val duration: Duration)

data class DayHistory(val date: LocalDate, val total: Duration, val entries: List<HistoryEntry>)

data class TrackUiState(
    val running: Session? = null,
    val elapsed: Duration = Duration.ZERO,
    val posture: PhonePosture? = null,
    val todayTotal: Duration = Duration.ZERO,
    val todayCount: Int = 0,
    val lastSevenDays: List<DayTotal> = emptyList(),
    val history: List<DayHistory> = emptyList(),
    val today: LocalDate = LocalDate.now(),
    val zone: ZoneId = ZoneId.systemDefault(),
    val demoEnabled: Boolean = false,
    val loaded: Boolean = false,
)
