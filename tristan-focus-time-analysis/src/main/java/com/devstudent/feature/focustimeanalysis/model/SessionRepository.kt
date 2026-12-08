package com.devstudent.feature.focustimeanalysis.model

import com.devstudent.feature.focustimeanalysis.model.database.SessionDao
import com.devstudent.feature.focustimeanalysis.model.database.SessionEntity
import com.devstudent.feature.focustimeanalysis.model.database.toSession
import java.time.Instant
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SessionRepository(private val sessionDao: SessionDao) {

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
}
