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

    @Query("UPDATE sessions SET endEpochMillis = :endEpochMillis WHERE id = :id")
    suspend fun finish(id: Long, endEpochMillis: Long)

    @Query("DELETE FROM sessions WHERE id = :id")
    suspend fun delete(id: Long)

    @Query("UPDATE sessions SET endEpochMillis = :endEpochMillis WHERE endEpochMillis IS NULL")
    suspend fun finishRunning(endEpochMillis: Long)
}
