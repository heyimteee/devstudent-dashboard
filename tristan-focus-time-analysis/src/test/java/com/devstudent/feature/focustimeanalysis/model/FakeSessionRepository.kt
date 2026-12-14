package com.devstudent.feature.focustimeanalysis.model

import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow

class FakeSessionRepository : SessionRepository {

    private val stored = MutableStateFlow<List<Session>>(emptyList())
    private var nextId = 1L

    override val sessions: Flow<List<Session>> = stored

    override suspend fun start(title: String, at: Instant): Long {
        val closed = stored.value.map { session ->
            if (session.isRunning) session.copy(end = at) else session
        }
        val session = Session(id = nextId, title = title, start = at, end = null)
        nextId += 1
        stored.value = closed + session
        return session.id
    }

    override suspend fun finish(id: Long, at: Instant) {
        stored.value = stored.value.map { session ->
            if (session.id == id) session.copy(end = at) else session
        }
    }

    override suspend fun discard(id: Long) {
        stored.value = stored.value.filterNot { session -> session.id == id }
    }

    override suspend fun recordPickup(id: Long) {
        stored.value = stored.value.map { session ->
            if (session.id == id) session.copy(pickups = session.pickups + 1) else session
        }
    }

    override suspend fun replaceAll(sessions: List<Session>) {
        stored.value = sessions.map { session ->
            val assigned = session.copy(id = nextId)
            nextId += 1
            assigned
        }
    }
}
