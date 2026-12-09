package com.devstudent.feature.focustimeanalysis.model

import androidx.room.withTransaction
import com.devstudent.feature.focustimeanalysis.model.database.FocusDatabase
import com.devstudent.feature.focustimeanalysis.model.database.SessionEntity
import com.devstudent.feature.focustimeanalysis.model.database.toNewEntity
import com.devstudent.feature.focustimeanalysis.model.database.toSession
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepository(private val database: FocusDatabase) {

    private val sessionDao = database.sessionDao()

    val sessions: Flow<List<Session>> = sessionDao.observeAll()
        .map { entities -> entities.map(SessionEntity::toSession) }

    suspend fun start(title: String, at: Instant): Long {
        sessionDao.finishRunning(at.toEpochMilli())
        return sessionDao.insert(
            SessionEntity(
                title = title,
                startEpochMillis = at.toEpochMilli(),
                endEpochMillis = null,
            ),
        )
    }

    suspend fun finish(id: Long, at: Instant) {
        sessionDao.finish(id, at.toEpochMilli())
    }

    suspend fun discard(id: Long) {
        sessionDao.delete(id)
    }

    suspend fun replaceAll(sessions: List<Session>) {
        database.withTransaction {
            sessionDao.deleteAll()
            sessionDao.insertAll(sessions.map(Session::toNewEntity))
        }
    }
}
