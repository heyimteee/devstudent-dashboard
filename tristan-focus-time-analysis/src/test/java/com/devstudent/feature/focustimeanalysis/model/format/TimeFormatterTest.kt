package com.devstudent.feature.focustimeanalysis.model.format

import java.time.Duration
import org.junit.Assert.assertEquals
import org.junit.Test

class TimeFormatterTest {

    @Test
    fun clockUsesMinutesUntilAnHourPasses() {
        assertEquals("0:00", TimeFormatter.clock(Duration.ZERO))
        assertEquals("0:07", TimeFormatter.clock(Duration.ofSeconds(7)))
        assertEquals("12:34", TimeFormatter.clock(Duration.ofSeconds(754)))
        assertEquals("1:02:03", TimeFormatter.clock(Duration.ofSeconds(3_723)))
    }

    @Test
    fun negativeClockValuesClampToZero() {
        assertEquals("0:00", TimeFormatter.clock(Duration.ofSeconds(-5)))
    }

    @Test
    fun durationReadsInHoursAndMinutes() {
        assertEquals("0m", TimeFormatter.duration(Duration.ZERO))
        assertEquals("<1m", TimeFormatter.duration(Duration.ofSeconds(30)))
        assertEquals("45m", TimeFormatter.duration(Duration.ofMinutes(45)))
        assertEquals("2h", TimeFormatter.duration(Duration.ofMinutes(120)))
        assertEquals("2h 15m", TimeFormatter.duration(Duration.ofMinutes(135)))
    }

    @Test
    fun durationIgnoresSecondsBelowAMinute() {
        assertEquals("1m", TimeFormatter.duration(Duration.ofSeconds(119)))
    }
}
