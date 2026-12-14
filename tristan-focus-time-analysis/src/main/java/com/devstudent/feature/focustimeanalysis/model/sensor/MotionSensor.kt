package com.devstudent.feature.focustimeanalysis.model.sensor

import kotlinx.coroutines.flow.Flow

data class AccelerometerSample(
    val x: Float,
    val y: Float,
    val z: Float,
    val timestampNanos: Long,
)

interface MotionSensor {

    val available: Boolean

    fun samples(): Flow<AccelerometerSample>
}
