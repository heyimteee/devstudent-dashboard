package com.devstudent.feature.focustimeanalysis.model.sensor

import kotlin.math.sqrt

enum class PhonePosture {
    WAITING,
    FACE_DOWN,
    PICKED_UP,
}

data class PostureUpdate(val posture: PhonePosture, val pickup: Boolean)

class FaceDownDetector(
    private val alpha: Float = 0.8f,
    private val enterRatio: Float = -0.8f,
    private val leaveRatio: Float = -0.6f,
    private val settleNanos: Long = 800_000_000L,
) {

    private val gravity = FloatArray(3)
    private var primed = false
    private var pendingFaceDown: Boolean? = null
    private var pendingSince = 0L

    var posture: PhonePosture = PhonePosture.WAITING
        private set

    fun update(sample: AccelerometerSample): PostureUpdate {
        lowPass(sample)
        val magnitude = sqrt(gravity[0] * gravity[0] + gravity[1] * gravity[1] + gravity[2] * gravity[2])
        if (magnitude < MIN_MAGNITUDE) return unchanged()

        val zRatio = gravity[2] / magnitude
        val faceDown = posture == PhonePosture.FACE_DOWN
        val wantsFaceDown = if (faceDown) zRatio < leaveRatio else zRatio < enterRatio
        if (wantsFaceDown == faceDown) {
            pendingFaceDown = null
            return unchanged()
        }

        if (pendingFaceDown != wantsFaceDown) {
            pendingFaceDown = wantsFaceDown
            pendingSince = sample.timestampNanos
        }
        if (sample.timestampNanos - pendingSince < settleNanos) return unchanged()

        pendingFaceDown = null
        val pickup = wantsFaceDown && posture == PhonePosture.PICKED_UP
        posture = if (wantsFaceDown) PhonePosture.FACE_DOWN else PhonePosture.PICKED_UP
        return PostureUpdate(posture, pickup)
    }

    private fun lowPass(sample: AccelerometerSample) {
        if (!primed) {
            gravity[0] = sample.x
            gravity[1] = sample.y
            gravity[2] = sample.z
            primed = true
            return
        }
        gravity[0] = alpha * gravity[0] + (1 - alpha) * sample.x
        gravity[1] = alpha * gravity[1] + (1 - alpha) * sample.y
        gravity[2] = alpha * gravity[2] + (1 - alpha) * sample.z
    }

    private fun unchanged(): PostureUpdate = PostureUpdate(posture, pickup = false)

    private companion object {

        const val MIN_MAGNITUDE = 1f
    }
}
