package com.devstudent.feature.focustimeanalysis.model.demo

import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.DayOfWeek
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlin.random.Random

class DemoDataSeeder(private val seed: Int = 2_026_1208) {

    fun generate(now: Instant, zone: ZoneId): List<Session> {
        val random = Random(seed)
        val today = now.atZone(zone).toLocalDate()
        val firstDay = today.minusMonths(3)
        val sessions = mutableListOf<Session>()
        var date = firstDay

        while (!date.isAfter(today)) {
            val weekend = date.dayOfWeek == DayOfWeek.SATURDAY || date.dayOfWeek == DayOfWeek.SUNDAY
            val active = random.nextDouble() < if (weekend) 0.5 else 0.78
            val restDay = date.dayOfMonth % 17 == 0

            if (active && !restDay) {
                val sessionCount = if (weekend) random.nextInt(1, 3) else random.nextInt(1, 4)
                var cursor = date
                    .atTime(randomStartHour(random), random.nextInt(0, 45))
                    .atZone(zone)
                    .toInstant()

                repeat(sessionCount) {
                    val minutes = if (weekend) {
                        random.nextInt(45, 166)
                    } else {
                        random.nextInt(30, 121)
                    }.toLong()
                    val end = cursor.plus(Duration.ofMinutes(minutes))
                    if (!end.isAfter(now)) {
                        sessions += Session(
                            id = 0,
                            title = titles.random(random),
                            start = cursor,
                            end = end,
                        )
                    }
                    cursor = end.plus(Duration.ofMinutes(random.nextInt(10, 60).toLong()))
                }
            }

            date = date.plusDays(1)
        }

        return withPickups(sessions, now)
    }

    private fun withPickups(sessions: List<Session>, now: Instant): List<Session> {
        val random = Random(seed + 1)
        return sessions.map { session ->
            val hours = session.durationAt(now).toMinutes() / 60.0
            val perHour = random.nextDouble(0.0, 2.5)
            session.copy(pickups = (hours * perHour).toInt())
        }
    }

    private fun randomStartHour(random: Random): Int = when (random.nextInt(10)) {
        in 0..3 -> random.nextInt(7, 11)
        in 4..6 -> random.nextInt(13, 18)
        else -> random.nextInt(19, 23)
    }

    private companion object {

        val titles = listOf(
            "PAM final project",
            "PAM final project",
            "PAM final project",
            "Thesis chapter 3",
            "Thesis chapter 3",
            "Android practice",
            "Android practice",
            "Algorithms assignment",
            "Database lab",
            "Clean Code",
            "Internship tasks",
            "Study group",
            "Portfolio site",
        )
    }
}
