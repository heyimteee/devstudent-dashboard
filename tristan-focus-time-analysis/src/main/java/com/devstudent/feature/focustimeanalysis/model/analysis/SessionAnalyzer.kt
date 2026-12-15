package com.devstudent.feature.focustimeanalysis.model.analysis

import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class SessionAnalyzer(private val zone: ZoneId) {

    fun analyze(sessions: List<Session>, period: AnalysisPeriod, now: Instant): InsightsReport {
        val today = now.atZone(zone).toLocalDate()
        val range = period.rangeFor(today)
        val days = daysBetween(range.start, today)
        val byDate = sessions
            .flatMap { SessionSlicer.slices(it, now, zone) }
            .groupBy(DaySlice::date)
            .mapValues { (_, slices) -> slices.fold(Duration.ZERO) { acc, slice -> acc + slice.duration } }

        val dailySeries = days.map { DayTotal(it, byDate[it] ?: Duration.ZERO) }
        val total = dailySeries.fold(Duration.ZERO) { acc, day -> acc + day.duration }
        val relevant = sessions.filter { it.overlaps(range, now) }
        val weekStart = AnalysisPeriod.WEEK.rangeFor(today).start
        val monthStart = AnalysisPeriod.MONTH.rangeFor(today).start

        return InsightsReport(
            total = total,
            weekTotal = sumIn(byDate, weekStart, today),
            monthTotal = sumIn(byDate, monthStart, today),
            dailyAverage = if (days.isEmpty()) Duration.ZERO else total.dividedBy(days.size.toLong()),
            daysElapsed = days.size,
            activeDays = dailySeries.count { it.duration > Duration.ZERO },
            sessionCount = relevant.size,
            currentStreak = streak(byDate, today),
            longestSession = relevant.maxByOrNull { it.durationAt(now) }
                ?.let { SessionTotal(it, it.durationAt(now)) },
            bestDay = dailySeries.filter { it.duration > Duration.ZERO }.maxByOrNull { it.duration },
            busiestWeekday = busiestWeekday(dailySeries),
            topTimeOfDay = topTimeOfDay(relevant, now),
            topActivity = topActivity(relevant, now),
            dailySeries = dailySeries,
            weeklySeries = weeklySeries(byDate, monthStart, today),
            movingAverage = movingAverage(byDate, days),
            pickups = relevant.sumOf(Session::pickups),
            pickupsPerHour = pickupsPerHour(relevant, now),
        )
    }

    private fun pickupsPerHour(sessions: List<Session>, now: Instant): Double {
        val time = sessions.fold(Duration.ZERO) { acc, session -> acc + session.durationAt(now) }
        if (time.isZero) return 0.0
        return sessions.sumOf(Session::pickups) / (time.toMillis() / MILLIS_PER_HOUR)
    }

    private fun daysBetween(start: LocalDate, endInclusive: LocalDate): List<LocalDate> {
        val days = mutableListOf<LocalDate>()
        var cursor = start
        while (!cursor.isAfter(endInclusive)) {
            days += cursor
            cursor = cursor.plusDays(1)
        }
        return days
    }

    private fun sumIn(byDate: Map<LocalDate, Duration>, start: LocalDate, endInclusive: LocalDate): Duration =
        byDate.entries
            .filter { !it.key.isBefore(start) && !it.key.isAfter(endInclusive) }
            .fold(Duration.ZERO) { acc, entry -> acc + entry.value }

    private fun Session.overlaps(range: ClosedRange<LocalDate>, now: Instant): Boolean {
        val finish = end ?: now
        if (!finish.isAfter(start)) return false
        val firstDay = start.atZone(zone).toLocalDate()
        val lastDay = finish.minusNanos(1).atZone(zone).toLocalDate()
        return !lastDay.isBefore(range.start) && !firstDay.isAfter(range.endInclusive)
    }

    private fun streak(byDate: Map<LocalDate, Duration>, today: LocalDate): Int {
        val active = byDate.filterValues { it > Duration.ZERO }.keys
        var cursor = if (today in active) today else today.minusDays(1)
        var count = 0
        while (cursor in active) {
            count += 1
            cursor = cursor.minusDays(1)
        }
        return count
    }

    private fun busiestWeekday(dailySeries: List<DayTotal>): WeekdayTotal? =
        dailySeries
            .groupBy { it.date.dayOfWeek }
            .map { (dayOfWeek, days) ->
                val total = days.fold(Duration.ZERO) { acc, day -> acc + day.duration }
                WeekdayTotal(dayOfWeek, total.dividedBy(days.size.toLong()))
            }
            .filter { it.average > Duration.ZERO }
            .sortedWith(compareByDescending<WeekdayTotal> { it.average }.thenBy { it.dayOfWeek.value })
            .firstOrNull()

    private fun topTimeOfDay(sessions: List<Session>, now: Instant): TimeOfDayTotal? =
        sessions
            .groupBy { TimeOfDay.fromHour(it.start.atZone(zone).hour) }
            .map { (timeOfDay, group) ->
                TimeOfDayTotal(
                    timeOfDay = timeOfDay,
                    duration = group.fold(Duration.ZERO) { acc, session -> acc + session.durationAt(now) },
                )
            }
            .filter { it.duration > Duration.ZERO }
            .maxByOrNull { it.duration }

    private fun topActivity(sessions: List<Session>, now: Instant): ActivityTotal? =
        sessions
            .groupBy { it.title.trim().lowercase() }
            .map { (_, group) ->
                ActivityTotal(
                    title = group.first().title.trim(),
                    duration = group.fold(Duration.ZERO) { acc, session -> acc + session.durationAt(now) },
                )
            }
            .filter { it.duration > Duration.ZERO }
            .maxByOrNull { it.duration }

    private fun weeklySeries(byDate: Map<LocalDate, Duration>, monthStart: LocalDate, today: LocalDate): List<WeekTotal> {
        val weeks = mutableListOf<WeekTotal>()
        var cursor = monthStart
        while (!cursor.isAfter(today)) {
            val weekEnd = minOf(cursor.plusDays(6), today)
            weeks += WeekTotal(cursor, sumIn(byDate, cursor, weekEnd))
            cursor = weekEnd.plusDays(1)
        }
        return weeks
    }

    private companion object {

        const val MILLIS_PER_HOUR = 3_600_000.0
    }
}
