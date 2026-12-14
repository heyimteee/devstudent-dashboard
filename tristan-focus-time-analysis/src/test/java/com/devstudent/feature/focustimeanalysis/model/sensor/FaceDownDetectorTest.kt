package com.devstudent.feature.focustimeanalysis.model.sensor

import kotlin.math.sqrt
import org.junit.Assert.assertEquals
import org.junit.Test

class FaceDownDetectorTest {

    private val detector = FaceDownDetector()
    private var clockNanos = 0L
    private var pickups = 0

    @Test
    fun startsWaitingAndStaysWaitingWhileFaceUp() {
        hold(zRatio = 1f, millis = 3_000)

        assertEquals(PhonePosture.WAITING, detector.posture)
        assertEquals(0, pickups)
    }

    @Test
    fun entersFaceDownAfterTheSettleTime() {
        hold(zRatio = -1f, millis = 400)
        assertEquals(PhonePosture.WAITING, detector.posture)

        hold(zRatio = -1f, millis = 1_000)
        assertEquals(PhonePosture.FACE_DOWN, detector.posture)
        assertEquals(0, pickups)
    }

    @Test
    fun ignoresAFlipShorterThanTheSettleTime() {
        hold(zRatio = -1f, millis = 2_000)
        hold(zRatio = 1f, millis = 400)
        hold(zRatio = -1f, millis = 2_000)

        assertEquals(PhonePosture.FACE_DOWN, detector.posture)
        assertEquals(0, pickups)
    }

    @Test
    fun reportsPickedUpWhileLifted() {
        hold(zRatio = -1f, millis = 2_000)
        hold(zRatio = 1f, millis = 2_000)

        assertEquals(PhonePosture.PICKED_UP, detector.posture)
        assertEquals(0, pickups)
    }

    @Test
    fun countsOnePickupWhenThePhoneReturnsFaceDown() {
        hold(zRatio = -1f, millis = 2_000)
        hold(zRatio = 1f, millis = 2_000)
        hold(zRatio = -1f, millis = 2_000)

        assertEquals(PhonePosture.FACE_DOWN, detector.posture)
        assertEquals(1, pickups)
    }

    @Test
    fun countsEveryCompletedPickup() {
        repeat(3) {
            hold(zRatio = -1f, millis = 2_000)
            hold(zRatio = 1f, millis = 2_000)
        }
        hold(zRatio = -1f, millis = 2_000)

        assertEquals(3, pickups)
    }

    @Test
    fun liftingToFinishIsNotCountedAsAPickup() {
        hold(zRatio = -1f, millis = 2_000)
        hold(zRatio = 1f, millis = 5_000)

        assertEquals(PhonePosture.PICKED_UP, detector.posture)
        assertEquals(0, pickups)
    }

    @Test
    fun aTiltBetweenTheThresholdsDoesNotEnterFaceDown() {
        hold(zRatio = -0.7f, millis = 3_000)

        assertEquals(PhonePosture.WAITING, detector.posture)
    }

    @Test
    fun noiseNearTheThresholdDoesNotFlicker() {
        hold(zRatio = -1f, millis = 2_000)
        repeat(30) { index ->
            hold(zRatio = if (index % 2 == 0) -0.65f else -0.75f, millis = 100)
        }

        assertEquals(PhonePosture.FACE_DOWN, detector.posture)
        assertEquals(0, pickups)
    }

    @Test
    fun readingsWithoutGravityAreIgnored() {
        hold(zRatio = -1f, millis = 2_000)
        repeat(60) { feed(0.3f, 0.2f, 0.1f) }

        assertEquals(PhonePosture.FACE_DOWN, detector.posture)
        assertEquals(0, pickups)
    }

    private fun hold(zRatio: Float, millis: Long) {
        val sideways = sqrt(1f - zRatio * zRatio) * GRAVITY
        repeat((millis / STEP_MILLIS).toInt()) {
            feed(sideways, 0f, zRatio * GRAVITY)
        }
    }

    private fun feed(x: Float, y: Float, z: Float) {
        clockNanos += STEP_MILLIS * 1_000_000L
        val update = detector.update(AccelerometerSample(x, y, z, clockNanos))
        if (update.pickup) pickups += 1
    }

    private companion object {

        const val GRAVITY = 9.81f
        const val STEP_MILLIS = 50L
    }
}
