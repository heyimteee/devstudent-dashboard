package com.devstudent.feature.focustimeanalysis.model

import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId

class MutableClock(
    initial: Instant,
    private val zoneId: ZoneId = ZoneId.of("Asia/Jakarta"),
) : Clock() {

    private var current: Instant = initial

    override fun getZone(): ZoneId = zoneId

    override fun withZone(zone: ZoneId): Clock =
        if (zone == zoneId) this else MutableClock(current, zone)

    override fun instant(): Instant = current

    fun setInstant(instant: Instant) {
        current = instant
    }

    fun advance(duration: Duration) {
        current = current.plus(duration)
    }
}
