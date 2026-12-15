package com.devstudent.feature.focustimeanalysis.model.analysis

import java.time.Duration
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MovingAverageTest {

    private fun date(dayOfMarch: Int): LocalDate = LocalDate.of(2026, 3, dayOfMarch)

    private fun daysIn(start: LocalDate, count: Int): List<LocalDate> =
        (0 until count).map { start.plusDays(it.toLong()) }

    @Test
    fun fullWindowUsesMeanOfSevenKnownDays() {
        val totals = mapOf(
            date(1) to Duration.ofHours(7),
            date(2) to Duration.ofHours(7),
        )

        val result = movingAverage(totals, daysIn(date(1), 7))

        assertEquals(Duration.ofHours(1), result.first().average)
        assertEquals(Duration.ofHours(2), result.last().average)
        assertEquals(date(7), result.last().date)
    }

    @Test
    fun firstDayOfRangeUsesPriorDays() {
        val totals = mapOf(
            LocalDate.of(2026, 2, 28) to Duration.ofHours(7),
            date(1) to Duration.ofHours(7),
        )

        val result = movingAverage(totals, daysIn(date(1), 3))

        assertEquals(Duration.ofHours(2), result.first().average)
        assertEquals(date(1), result.first().date)
    }

    @Test
    fun daysBeforeRangeStartAreIncludedInEveryWindow() {
        val totals = mapOf(
            LocalDate.of(2026, 2, 26) to Duration.ofHours(14),
        )

        val result = movingAverage(totals, listOf(LocalDate.of(2026, 2, 27), LocalDate.of(2026, 2, 28)))

        assertEquals(listOf(Duration.ofHours(2), Duration.ofHours(2)), result.map { it.average })
    }

    @Test
    fun missingDaysCountAsZeroAndOldDaysLeaveTheWindow() {
        val totals = mapOf(date(1) to Duration.ofHours(14))

        val result = movingAverage(totals, daysIn(date(1), 8))

        assertEquals(Duration.ofHours(2), result.first().average)
        assertEquals(Duration.ofHours(2), result[6].average)
        assertEquals(Duration.ZERO, result.last().average)
    }

    @Test
    fun emptyInputReturnsZerosForEveryDay() {
        val result = movingAverage(emptyMap(), daysIn(date(1), 3))

        assertEquals(3, result.size)
        assertTrue(result.all { it.average == Duration.ZERO })
        assertEquals(daysIn(date(1), 3), result.map { it.date })
    }

    @Test
    fun emptyDaysReturnsEmptyList() {
        val totals = mapOf(date(1) to Duration.ofHours(7))

        assertTrue(movingAverage(totals, emptyList()).isEmpty())
    }

    @Test
    fun windowLargerThanHistoryStillDividesByFullWindow() {
        val totals = mapOf(date(1) to Duration.ofHours(14))

        val result = movingAverage(totals, daysIn(date(1), 3))

        assertEquals(
            listOf(Duration.ofHours(2), Duration.ofHours(2), Duration.ofHours(2)),
            result.map { it.average },
        )
    }

    @Test
    fun customWindowAndWindowOfOne() {
        val totals = mapOf(
            date(1) to Duration.ofHours(2),
            date(2) to Duration.ofHours(4),
        )

        val twoDay = movingAverage(totals, daysIn(date(1), 2), window = 2)
        val oneDay = movingAverage(totals, daysIn(date(1), 2), window = 1)

        assertEquals(Duration.ofHours(1), twoDay.first().average)
        assertEquals(Duration.ofHours(3), twoDay.last().average)
        assertEquals(totals.values.toList(), oneDay.map { it.average })
    }
}
