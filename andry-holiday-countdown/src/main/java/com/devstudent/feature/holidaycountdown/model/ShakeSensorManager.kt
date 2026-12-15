package com.devstudent.feature.holidaycountdown.model

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

class ShakeSensorManager(
    context: Context,
    private val onAccelerationUpdated: (Float) -> Unit,
    private val onShakeDetected: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var isListening = false
    private var lastShakeTimestamp = 0L
    private var lastUiUpdateTimestamp = 0L

    val isAvailable: Boolean
        get() = accelerometer != null

    fun start() {
        val sensor = accelerometer ?: return
        if (isListening) return
        sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_UI)
        isListening = true
    }

    fun stop() {
        if (!isListening) return
        sensorManager?.unregisterListener(this)
        isListening = false
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type != Sensor.TYPE_ACCELEROMETER) return

        val gX = event.values[0] / SensorManager.GRAVITY_EARTH
        val gY = event.values[1] / SensorManager.GRAVITY_EARTH
        val gZ = event.values[2] / SensorManager.GRAVITY_EARTH
        val gForce = sqrt(gX * gX + gY * gY + gZ * gZ)

        val now = System.currentTimeMillis()
        if (now - lastUiUpdateTimestamp >= UI_UPDATE_INTERVAL_MS) {
            lastUiUpdateTimestamp = now
            onAccelerationUpdated(gForce)
        }

        if (gForce >= SHAKE_THRESHOLD_G && now - lastShakeTimestamp >= SHAKE_COOLDOWN_MS) {
            lastShakeTimestamp = now
            onAccelerationUpdated(gForce)
            onShakeDetected()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit

    companion object {
        const val SHAKE_THRESHOLD_G = 2.20f
        private const val SHAKE_COOLDOWN_MS = 1500L
        private const val UI_UPDATE_INTERVAL_MS = 200L
    }
}