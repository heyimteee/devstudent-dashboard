package com.devstudent.feature.focustimeanalysis.model.analysis

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import org.junit.Assert.assertEquals
import org.junit.Test

class AnalysisPeriodTest {

    @Test
    fun weekRangeCoversExactlySevenDaysIncludingToday() {
        val today = LocalDate.of(2026, 3, 23)

        val range = AnalysisPeriod.WEEK.rangeFor(today)

        assertEquals(today.minusDays(6), range.start)
        assertEquals(today, range.endInclusive)
        assertEquals(7, ChronoUnit.DAYS.between(range.start, range.endInclusive) + 1)
    }

    @Test
    fun weekRangeOnFridayAlsoCoversExactlySevenDays() {
        val today = LocalDate.of(2026, 3, 20)

        val range = AnalysisPeriod.WEEK.rangeFor(today)

        assertEquals(LocalDate.of(2026, 3, 14), range.start)
        assertEquals(today, range.endInclusive)
        assertEquals(7, ChronoUnit.DAYS.between(range.start, range.endInclusive) + 1)
    }

    @Test
    fun weekLabelReadsLast7Days() {
        assertEquals("Last 7 days", AnalysisPeriod.WEEK.label)
        assertEquals("This month", AnalysisPeriod.MONTH.label)
    }

    @Test
    fun periodNounsCompleteTheSentences() {
        assertEquals("in the last 7 days", AnalysisPeriod.WEEK.noun)
        assertEquals("this month", AnalysisPeriod.MONTH.noun)
    }

    @Test
    fun monthRangeStillStartsOnFirstOfMonthAndEndsToday() {
        val today = LocalDate.of(2026, 3, 23)

        val range = AnalysisPeriod.MONTH.rangeFor(today)

        assertEquals(LocalDate.of(2026, 3, 1), range.start)
        assertEquals(today, range.endInclusive)
    }
}
