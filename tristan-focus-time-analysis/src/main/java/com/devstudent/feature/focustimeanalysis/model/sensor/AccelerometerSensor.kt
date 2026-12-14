package com.devstudent.feature.focustimeanalysis.model.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.emptyFlow

class AccelerometerSensor(context: Context) : MotionSensor {

    private val sensorManager: SensorManager? =
        context.applicationContext.getSystemService(SensorManager::class.java)
    private val accelerometer: Sensor? =
        sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    override val available: Boolean
        get() = accelerometer != null

    override fun samples(): Flow<AccelerometerSample> {
        val manager = sensorManager ?: return emptyFlow()
        val sensor = accelerometer ?: return emptyFlow()

        return callbackFlow {
            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    trySend(
                        AccelerometerSample(
                            x = event.values[0],
                            y = event.values[1],
                            z = event.values[2],
                            timestampNanos = event.timestamp,
                        ),
                    )
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
            awaitClose { manager.unregisterListener(listener) }
        }.conflate()
    }
}
