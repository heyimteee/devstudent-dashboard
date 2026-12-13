package com.devstudent.feature.focustimeanalysis.model

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Test

class MidnightTickerTest {

    private val jakarta = ZoneId.of("Asia/Jakarta")
    private val newYork = ZoneId.of("America/New_York")
    private val berlin = ZoneId.of("Europe/Berlin")

    private fun clockAt(instant: String, zone: ZoneId): Clock = Clock.fixed(Instant.parse(instant), zone)

    @Test
    fun normalTimeUntilNextMidnight() {
        val clock = clockAt("2026-03-20T03:00:00Z", jakarta)

        assertEquals(Duration.ofHours(14).toMillis(), millisUntilNextDay(clock))
    }

    @Test
    fun oneSecondBeforeMidnight() {
        val clock = clockAt("2026-03-20T16:59:59Z", jakarta)

        assertEquals(1_000L, millisUntilNextDay(clock))
    }

    @Test
    fun exactlyAtMidnightWaitsUntilFollowingMidnight() {
        val clock = clockAt("2026-03-20T17:00:00Z", jakarta)

        assertEquals(Duration.ofDays(1).toMillis(), millisUntilNextDay(clock))
    }

    @Test
    fun springForwardDayInNewYorkIsTwentyThreeHours() {
        val clock = clockAt("2026-03-08T05:00:00Z", newYork)

        assertEquals(Duration.ofHours(23).toMillis(), millisUntilNextDay(clock))
    }

    @Test
    fun springForwardDayInBerlinIsTwentyThreeHours() {
        val clock = clockAt("2026-03-28T23:00:00Z", berlin)

        assertEquals(Duration.ofHours(23).toMillis(), millisUntilNextDay(clock))
    }

    @Test
    fun fallBackDayInNewYorkIsTwentyFiveHours() {
        val clock = clockAt("2026-11-01T04:00:00Z", newYork)

        assertEquals(Duration.ofHours(25).toMillis(), millisUntilNextDay(clock))
    }
}
