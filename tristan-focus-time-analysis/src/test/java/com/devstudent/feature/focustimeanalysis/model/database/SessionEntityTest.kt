package com.devstudent.feature.focustimeanalysis.model.database

import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.Instant
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionEntityTest {

    @Test
    fun pickupsSurviveTheRoundTrip() {
        val session = Session(
            id = 0,
            title = "Thesis chapter 3",
            start = Instant.parse("2026-12-14T02:00:00Z"),
            end = Instant.parse("2026-12-14T03:30:00Z"),
            pickups = 4,
        )

        assertEquals(session, session.toNewEntity().toSession())
    }

    @Test
    fun newSessionsStartWithoutPickups() {
        val entity = SessionEntity(title = "Database lab", startEpochMillis = 0, endEpochMillis = null)

        assertEquals(0, entity.pickups)
        assertEquals(0, entity.toSession().pickups)
    }
}
