package com.devstudent.feature.focustimeanalysis.model

import java.time.Clock
import java.time.Duration
import java.time.Instant
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

fun millisUntilNextDay(clock: Clock): Long {
    val now: Instant = clock.instant()
    val zone = clock.zone
    val nextMidnight = now.atZone(zone).toLocalDate().plusDays(1).atStartOfDay(zone).toInstant()
    return Duration.between(now, nextMidnight).toMillis()
}

fun midnightTicks(clock: Clock): Flow<Instant> = flow {
    while (true) {
        delay(millisUntilNextDay(clock))
        emit(clock.instant())
    }
}
