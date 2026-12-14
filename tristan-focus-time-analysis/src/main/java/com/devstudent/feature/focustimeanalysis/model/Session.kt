package com.devstudent.feature.focustimeanalysis.model

import java.time.Duration
import java.time.Instant

data class Session(
    val id: Long,
    val title: String,
    val start: Instant,
    val end: Instant?,
    val pickups: Int = 0,
) {
    val isRunning: Boolean
        get() = end == null

    fun durationAt(now: Instant): Duration {
        val finish = end ?: now
        return if (finish.isAfter(start)) Duration.between(start, finish) else Duration.ZERO
    }
}
