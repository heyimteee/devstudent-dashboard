package com.devstudent.feature.focustimeanalysis.model.database

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {

    @Query("SELECT * FROM sessions ORDER BY startEpochMillis DESC")
    fun observeAll(): Flow<List<SessionEntity>>

    @Insert
    suspend fun insert(session: SessionEntity): Long

    @Insert
    suspend fun insertAll(sessions: List<SessionEntity>)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()

    @Query("UPDATE sessions SET endEpochMillis = :endEpochMillis WHERE id = :id")
    suspend fun finish(id: Long, endEpochMillis: Long)

    @Query("UPDATE sessions SET pickups = pickups + 1 WHERE id = :id")
    suspend fun addPickup(id: Long)

    @Query("UPDATE sessions SET endEpochMillis = :endEpochMillis WHERE endEpochMillis IS NULL")
    suspend fun finishRunning(endEpochMillis: Long)
}
