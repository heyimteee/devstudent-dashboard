package com.devstudent.feature.focustimeanalysis.model.analysis

import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SessionAnalyzerTest {

    private val zone = ZoneId.of("Asia/Jakarta")
    private val analyzer = SessionAnalyzer(zone)
    private val now: Instant = Instant.parse("2026-03-20T15:00:00Z")

    private fun session(
        id: Long,
        title: String = "PAM",
        start: String,
        end: String? = null,
        pickups: Int = 0,
    ): Session =
        Session(
            id = id,
            title = title,
            start = Instant.parse(start),
            end = end?.let { Instant.parse(it) },
            pickups = pickups,
        )

    @Test
    fun pickupsPerHourDividesPickupsBySessionHours() {
        val sessions = listOf(
            session(1, start = "2026-03-16T02:00:00Z", end = "2026-03-16T03:00:00Z", pickups = 3),
            session(2, start = "2026-03-17T02:00:00Z", end = "2026-03-17T05:00:00Z", pickups = 1),
            session(3, start = "2026-03-05T02:00:00Z", end = "2026-03-05T04:00:00Z", pickups = 9),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(4, report.pickups)
        assertEquals(1.0, report.pickupsPerHour, 1e-9)
    }

    @Test
    fun monthPeriodIncludesEarlierPickups() {
        val sessions = listOf(
            session(1, start = "2026-03-16T02:00:00Z", end = "2026-03-16T03:00:00Z", pickups = 3),
            session(2, start = "2026-03-05T02:00:00Z", end = "2026-03-05T04:00:00Z", pickups = 3),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.MONTH, now)

        assertEquals(6, report.pickups)
        assertEquals(2.0, report.pickupsPerHour, 1e-9)
    }

    @Test
    fun periodWithoutPickupsHasAZeroRate() {
        val sessions = listOf(
            session(1, start = "2026-03-16T02:00:00Z", end = "2026-03-16T04:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(0, report.pickups)
        assertEquals(0.0, report.pickupsPerHour, 0.0)
    }

    @Test
    fun emptyPeriodHasAZeroRate() {
        val report = analyzer.analyze(emptyList(), AnalysisPeriod.WEEK, now)

        assertEquals(0, report.pickups)
        assertEquals(0.0, report.pickupsPerHour, 0.0)
    }

    @Test
    fun runningSessionCountsItsTimeUpToNow() {
        val sessions = listOf(
            session(1, start = "2026-03-20T13:00:00Z", pickups = 1),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(1, report.pickups)
        assertEquals(0.5, report.pickupsPerHour, 1e-9)
    }

    @Test
    fun emptyHistoryReturnsZeroedReport() {
        val report = analyzer.analyze(emptyList(), AnalysisPeriod.WEEK, now)

        assertEquals(Duration.ZERO, report.total)
        assertEquals(0, report.sessionCount)
        assertEquals(0, report.currentStreak)
        assertEquals(7, report.dailySeries.size)
        assertEquals(LocalDate.of(2026, 3, 14), report.dailySeries.first().date)
        assertEquals(LocalDate.of(2026, 3, 20), report.dailySeries.last().date)
        assertNull(report.bestDay)
        assertNull(report.longestSession)
        assertNull(report.topActivity)
        assertNull(report.busiestWeekday)
    }

    @Test
    fun totalsAndBestDayUseLocalDays() {
        val sessions = listOf(
            session(1, start = "2026-03-16T02:00:00Z", end = "2026-03-16T03:00:00Z"),
            session(2, start = "2026-03-16T06:00:00Z", end = "2026-03-16T07:00:00Z"),
            session(3, start = "2026-03-17T02:00:00Z", end = "2026-03-17T05:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(Duration.ofHours(5), report.total)
        assertEquals(LocalDate.of(2026, 3, 17), report.bestDay?.date)
        assertEquals(Duration.ofHours(3), report.bestDay?.duration)
        assertEquals(3, report.sessionCount)
        assertEquals(7, report.daysElapsed)
        assertEquals(Duration.ofMinutes(300).dividedBy(7), report.dailyAverage)
    }

    @Test
    fun sessionAcrossMidnightSplitsIntoTwoDays() {
        val sessions = listOf(
            session(1, start = "2026-03-18T16:30:00Z", end = "2026-03-18T17:30:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        val wednesday = report.dailySeries.first { it.date == LocalDate.of(2026, 3, 18) }
        val thursday = report.dailySeries.first { it.date == LocalDate.of(2026, 3, 19) }
        assertEquals(Duration.ofMinutes(30), wednesday.duration)
        assertEquals(Duration.ofMinutes(30), thursday.duration)
        assertEquals(Duration.ofHours(1), report.total)
    }

    @Test
    fun periodBoundariesRespectWeekAndMonth() {
        val sessions = listOf(
            session(1, start = "2026-03-13T02:00:00Z", end = "2026-03-13T03:00:00Z"),
        )

        assertEquals(Duration.ZERO, analyzer.analyze(sessions, AnalysisPeriod.WEEK, now).total)

        val month = analyzer.analyze(sessions, AnalysisPeriod.MONTH, now)
        assertEquals(Duration.ofHours(1), month.total)
        assertEquals(Duration.ZERO, month.weekTotal)
        assertEquals(Duration.ofHours(1), month.monthTotal)
    }

    @Test
    fun mondayReportIncludesPreviousThursdayAndFriday() {
        val mondayNow = Instant.parse("2026-03-23T15:00:00Z")
        val sessions = listOf(
            session(1, "Thursday", "2026-03-19T02:00:00Z", "2026-03-19T03:00:00Z"),
            session(2, "Friday", "2026-03-20T02:00:00Z", "2026-03-20T04:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, mondayNow)

        assertEquals(Duration.ofHours(3), report.total)
        assertEquals(Duration.ofHours(3), report.weekTotal)
        assertEquals(2, report.sessionCount)
        assertEquals(7, report.dailySeries.size)
        assertEquals(LocalDate.of(2026, 3, 17), report.dailySeries.first().date)
        assertEquals(LocalDate.of(2026, 3, 23), report.dailySeries.last().date)
        assertEquals(LocalDate.of(2026, 3, 20), report.bestDay?.date)
        assertEquals(Duration.ofHours(2), report.bestDay?.duration)
    }

    @Test
    fun sessionSixDaysAgoCountsAndSevenDaysAgoDoesNot() {
        val sessions = listOf(
            session(1, "SevenDaysAgo", "2026-03-13T02:00:00Z", "2026-03-13T04:00:00Z"),
            session(2, "SixDaysAgo", "2026-03-14T02:00:00Z", "2026-03-14T03:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(Duration.ofHours(1), report.total)
        assertEquals(Duration.ofHours(1), report.weekTotal)
        assertEquals(1, report.sessionCount)
        assertEquals(LocalDate.of(2026, 3, 14), report.dailySeries.first().date)
        assertEquals(Duration.ofHours(1), report.dailySeries.first().duration)
    }

    @Test
    fun longestSessionKeepsTitleAndDuration() {
        val sessions = listOf(
            session(1, "Reading", "2026-03-16T02:00:00Z", "2026-03-16T02:30:00Z"),
            session(2, "Thesis", "2026-03-17T02:00:00Z", "2026-03-17T04:30:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals("Thesis", report.longestSession?.session?.title)
        assertEquals(Duration.ofMinutes(150), report.longestSession?.duration)
    }

    @Test
    fun topActivityIgnoresCaseAndSpacing() {
        val sessions = listOf(
            session(1, "pam", "2026-03-16T02:00:00Z", "2026-03-16T03:00:00Z"),
            session(2, " PAM ", "2026-03-17T02:00:00Z", "2026-03-17T04:00:00Z"),
            session(3, "Thesis", "2026-03-18T02:00:00Z", "2026-03-18T03:30:00Z"),
        )

        val activity = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now).topActivity

        assertEquals("pam", activity?.title)
        assertEquals(Duration.ofHours(3), activity?.duration)
    }

    @Test
    fun productiveTimeOfDayUsesSessionStart() {
        val sessions = listOf(
            session(1, "Morning", "2026-03-16T02:00:00Z", "2026-03-16T04:00:00Z"),
            session(2, "Evening", "2026-03-18T12:00:00Z", "2026-03-18T15:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(TimeOfDay.EVENING, report.topTimeOfDay?.timeOfDay)
        assertEquals(Duration.ofHours(3), report.topTimeOfDay?.duration)
    }

    @Test
    fun streakCountsBackFromToday() {
        val sessions = listOf(
            session(1, "Monday", "2026-03-16T02:00:00Z", "2026-03-16T03:00:00Z"),
            session(2, "Wednesday", "2026-03-18T02:00:00Z", "2026-03-18T03:00:00Z"),
            session(3, "Thursday", "2026-03-19T02:00:00Z", "2026-03-19T03:00:00Z"),
            session(4, "Friday", "2026-03-20T02:00:00Z", "2026-03-20T03:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(3, report.currentStreak)
    }

    @Test
    fun streakEndsAtYesterdayWhenTodayIsEmpty() {
        val sessions = listOf(
            session(1, "Wednesday", "2026-03-18T02:00:00Z", "2026-03-18T03:00:00Z"),
            session(2, "Thursday", "2026-03-19T02:00:00Z", "2026-03-19T03:00:00Z"),
        )

        assertEquals(2, analyzer.analyze(sessions, AnalysisPeriod.WEEK, now).currentStreak)
    }

    @Test
    fun runningSessionCountsUpToNow() {
        val sessions = listOf(
            session(1, start = "2026-03-20T14:00:00Z"),
        )

        val report = analyzer.analyze(sessions, AnalysisPeriod.WEEK, now)

        assertEquals(Duration.ofHours(1), report.total)
        assertEquals(1, report.sessionCount)
        assertEquals(1, report.currentStreak)
    }

    @Test
    fun busiestWeekdayUsesAveragePerOccurrence() {
        val sessions = listOf(
            session(1, "Saturday", "2026-03-07T02:00:00Z", "2026-03-07T04:00:00Z"),
            session(2, "Monday", "2026-03-02T02:00:00Z", "2026-03-02T03:00:00Z"),
            session(3, "Monday", "2026-03-09T02:00:00Z", "2026-03-09T03:00:00Z"),
        )

        val weekday = analyzer.analyze(sessions, AnalysisPeriod.MONTH, now).busiestWeekday

        assertEquals(DayOfWeek.SATURDAY, weekday?.dayOfWeek)
        assertEquals(Duration.ofHours(1), weekday?.average)
    }

    @Test
    fun busiestWeekdayPrefersSteadyFridaysOverOneBusySaturday() {
        val laterNow = Instant.parse("2026-03-28T15:00:00Z")
        val sessions = listOf(
            session(1, "Saturday", "2026-03-07T02:00:00Z", "2026-03-07T07:00:00Z"),
            session(2, "Friday", "2026-03-06T02:00:00Z", "2026-03-06T04:00:00Z"),
            session(3, "Friday", "2026-03-13T02:00:00Z", "2026-03-13T04:00:00Z"),
            session(4, "Friday", "2026-03-20T02:00:00Z", "2026-03-20T04:00:00Z"),
            session(5, "Friday", "2026-03-27T02:00:00Z", "2026-03-27T04:00:00Z"),
        )

        val weekday = analyzer.analyze(sessions, AnalysisPeriod.MONTH, laterNow).busiestWeekday

        assertEquals(DayOfWeek.FRIDAY, weekday?.dayOfWeek)
        assertEquals(Duration.ofHours(2), weekday?.average)
    }

    @Test
    fun busiestWeekdayBreaksTieTowardsMonday() {
        val sessions = listOf(
            session(1, "Sunday", "2026-03-01T02:00:00Z", "2026-03-01T03:00:00Z"),
            session(2, "Monday", "2026-03-02T02:00:00Z", "2026-03-02T03:00:00Z"),
        )

        val weekday = analyzer.analyze(sessions, AnalysisPeriod.MONTH, now).busiestWeekday

        assertEquals(DayOfWeek.MONDAY, weekday?.dayOfWeek)
        assertEquals(Duration.ofMinutes(20), weekday?.average)
    }

    @Test
    fun busiestWeekdayReturnsNullWhenThereIsNoActivity() {
        val weekday = analyzer.analyze(emptyList(), AnalysisPeriod.MONTH, now).busiestWeekday

        assertNull(weekday)
    }

    @Test
    fun busiestWeekdayHandlesWeekdayOccurringOnceInShortRange() {
        val earlyNow = Instant.parse("2026-03-02T15:00:00Z")
        val sessions = listOf(
            session(1, "Sunday", "2026-03-01T02:00:00Z", "2026-03-01T05:00:00Z"),
        )

        val weekday = analyzer.analyze(sessions, AnalysisPeriod.MONTH, earlyNow).busiestWeekday

        assertEquals(DayOfWeek.SUNDAY, weekday?.dayOfWeek)
        assertEquals(Duration.ofHours(3), weekday?.average)
    }

    @Test
    fun monthBuildsWeeklySeriesUntilToday() {
        val report = analyzer.analyze(emptyList(), AnalysisPeriod.MONTH, now)

        assertEquals(3, report.weeklySeries.size)
        assertEquals(LocalDate.of(2026, 3, 1), report.weeklySeries.first().start)
        assertEquals(LocalDate.of(2026, 3, 15), report.weeklySeries.last().start)
    }
}
