package com.devstudent.feature.focustimeanalysis.model.demo

import java.time.Instant
import java.time.LocalDate
import java.time.Month
import java.time.ZoneId
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DemoDataSeederTest {

    private val zone = ZoneId.of("Asia/Jakarta")
    private val now: Instant = Instant.parse("2026-12-08T14:17:00Z")
    private val seeder = DemoDataSeeder()

    @Test
    fun generatesThreeMonthsOfFinishedSessions() {
        val sessions = seeder.generate(now, zone)

        assertTrue("expected a full quarter of sessions", sessions.size > 70)
        assertTrue(sessions.all { it.end != null })
        assertTrue(sessions.all { it.end!!.isAfter(it.start) })
        assertTrue(sessions.none { it.end!!.isAfter(now) })

        val firstDay = sessions.minOf { it.start }.atZone(zone).toLocalDate()
        assertFalse(firstDay.isBefore(LocalDate.of(2026, 9, 8)))
        assertTrue(sessions.any { it.start.atZone(zone).toLocalDate().month == Month.DECEMBER })
        assertTrue(sessions.map { it.title }.toSet().size >= 6)
    }

    @Test
    fun sessionsDoNotOverlap() {
        val ordered = seeder.generate(now, zone).sortedBy { it.start }

        ordered.zipWithNext().forEach { (first, second) ->
            val firstEnd = checkNotNull(first.end)
            assertFalse(
                "session ${first.title} overlaps ${second.title}",
                second.start.isBefore(firstEnd),
            )
        }
    }

    @Test
    fun seedIsDeterministic() {
        assertEquals(seeder.generate(now, zone), seeder.generate(now, zone))
    }

    @Test
    fun pickupsStayWithinTheGeneratedRate() {
        val sessions = seeder.generate(now, zone)

        sessions.forEach { session ->
            val hours = session.durationAt(now).toMinutes() / 60.0
            assertTrue(session.pickups >= 0)
            assertTrue("too many pickups in ${session.title}", session.pickups <= hours * 2.5)
        }
        assertTrue(sessions.any { it.pickups > 0 })
        assertTrue(sessions.any { it.pickups == 0 })
    }

    @Test
    fun pickupsDoNotChangeTheGeneratedTimes() {
        val sessions = seeder.generate(now, zone)

        assertEquals(108, sessions.size)
        assertEquals(Instant.parse("2026-09-09T03:40:00Z"), sessions.first().start)
        assertEquals(Instant.parse("2026-12-08T10:28:00Z"), sessions.last().end)
        assertEquals(387_317_455_980_000L, sessions.sumOf { it.start.toEpochMilli() + it.end!!.toEpochMilli() })
    }

    @Test
    fun nothingIsGeneratedBeforeTheQuarterStarts() {
        val start = now.atZone(zone).toLocalDate().minusMonths(3)
        val sessions = seeder.generate(now, zone)

        assertTrue(sessions.all { !it.start.atZone(zone).toLocalDate().isBefore(start) })
    }
}
