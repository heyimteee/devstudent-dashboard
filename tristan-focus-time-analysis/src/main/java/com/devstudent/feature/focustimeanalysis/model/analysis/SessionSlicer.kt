package com.devstudent.feature.focustimeanalysis.model.analysis

import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

data class DaySlice(val date: LocalDate, val duration: Duration)

object SessionSlicer {

    fun slices(session: Session, now: Instant, zone: ZoneId): List<DaySlice> {
        val end = session.end ?: now
        if (!end.isAfter(session.start)) return emptyList()

        val slices = mutableListOf<DaySlice>()
        var cursor = session.start

        while (cursor.isBefore(end)) {
            val date = cursor.atZone(zone).toLocalDate()
            val nextDayStart = date.plusDays(1).atStartOfDay(zone).toInstant()
            val sliceEnd = if (nextDayStart.isBefore(end)) nextDayStart else end
            if (!sliceEnd.isAfter(cursor)) break
            slices += DaySlice(date, Duration.between(cursor, sliceEnd))
            cursor = sliceEnd
        }

        return slices
    }
}
