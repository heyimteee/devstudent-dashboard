package com.devstudent.feature.focustimeanalysis.model.sensor

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow

class FakeMotionSensor(override val available: Boolean = true) : MotionSensor {

    private val readings = MutableSharedFlow<AccelerometerSample>(extraBufferCapacity = 1_000)
    private var timestampNanos = 0L

    val subscribers: Int
        get() = readings.subscriptionCount.value

    override fun samples(): Flow<AccelerometerSample> = readings

    fun hold(faceDown: Boolean, millis: Long) {
        repeat((millis / STEP_MILLIS).toInt()) {
            timestampNanos += STEP_MILLIS * 1_000_000L
            readings.tryEmit(AccelerometerSample(0f, 0f, if (faceDown) -GRAVITY else GRAVITY, timestampNanos))
        }
    }

    private companion object {

        const val GRAVITY = 9.81f
        const val STEP_MILLIS = 50L
    }
}
