package com.devstudent.feature.focustimeanalysis.model

import androidx.room.withTransaction
import com.devstudent.feature.focustimeanalysis.model.database.FocusDatabase
import com.devstudent.feature.focustimeanalysis.model.database.SessionEntity
import com.devstudent.feature.focustimeanalysis.model.database.toNewEntity
import com.devstudent.feature.focustimeanalysis.model.database.toSession
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface SessionRepository {

    val sessions: Flow<List<Session>>

    suspend fun start(title: String, at: Instant): Long

    suspend fun finish(id: Long, at: Instant)

    suspend fun discard(id: Long)

    suspend fun recordPickup(id: Long)

    suspend fun replaceAll(sessions: List<Session>)
}

class RoomSessionRepository(private val database: FocusDatabase) : SessionRepository {

    private val sessionDao = database.sessionDao()

    override val sessions: Flow<List<Session>> = sessionDao.observeAll()
        .map { entities -> entities.map(SessionEntity::toSession) }

    override suspend fun start(title: String, at: Instant): Long {
        sessionDao.finishRunning(at.toEpochMilli())
        return sessionDao.insert(
            SessionEntity(
                title = title,
                startEpochMillis = at.toEpochMilli(),
                endEpochMillis = null,
            ),
        )
    }

    override suspend fun finish(id: Long, at: Instant) {
        sessionDao.finish(id, at.toEpochMilli())
    }

    override suspend fun discard(id: Long) {
        sessionDao.delete(id)
    }

    override suspend fun recordPickup(id: Long) {
        sessionDao.addPickup(id)
    }

    override suspend fun replaceAll(sessions: List<Session>) {
        database.withTransaction {
            sessionDao.deleteAll()
            sessionDao.insertAll(sessions.map(Session::toNewEntity))
        }
    }
}
