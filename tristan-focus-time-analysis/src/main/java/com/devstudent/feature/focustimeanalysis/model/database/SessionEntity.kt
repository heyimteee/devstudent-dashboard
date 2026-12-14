package com.devstudent.feature.focustimeanalysis.model.database

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.devstudent.feature.focustimeanalysis.model.Session
import java.time.Instant

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val startEpochMillis: Long,
    val endEpochMillis: Long?,
    @ColumnInfo(defaultValue = "0") val pickups: Int = 0,
)

fun SessionEntity.toSession(): Session = Session(
    id = id,
    title = title,
    start = Instant.ofEpochMilli(startEpochMillis),
    end = endEpochMillis?.let(Instant::ofEpochMilli),
    pickups = pickups,
)

fun Session.toNewEntity(): SessionEntity = SessionEntity(
    id = 0,
    title = title,
    startEpochMillis = start.toEpochMilli(),
    endEpochMillis = end?.toEpochMilli(),
    pickups = pickups,
)
