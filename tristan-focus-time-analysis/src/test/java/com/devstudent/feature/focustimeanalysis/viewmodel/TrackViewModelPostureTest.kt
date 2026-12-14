package com.devstudent.feature.focustimeanalysis.viewmodel

import androidx.lifecycle.viewModelScope
import com.devstudent.feature.focustimeanalysis.model.FakeSessionRepository
import com.devstudent.feature.focustimeanalysis.model.MutableClock
import com.devstudent.feature.focustimeanalysis.model.sensor.FakeMotionSensor
import com.devstudent.feature.focustimeanalysis.model.sensor.PhonePosture
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TrackViewModelPostureTest {

    private val testDispatcher = StandardTestDispatcher()
    private val clock = MutableClock(Instant.parse("2026-12-14T03:00:00Z"), ZoneId.of("Asia/Jakarta"))
    private val repository = FakeSessionRepository()
    private var sensor = FakeMotionSensor()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun createViewModel(): TrackViewModel = TrackViewModel(
        repository = repository,
        clock = clock,
        demoSeeder = null,
        motionSensor = sensor,
        computeDispatcher = testDispatcher,
    )

    private suspend fun TestScope.runWithViewModel(block: suspend TestScope.(TrackViewModel) -> Unit) {
        val viewModel = createViewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
        try {
            block(viewModel)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun sensorIsNotRegisteredWithoutARunningSession() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            runCurrent()

            assertEquals(0, sensor.subscribers)
            assertNull(viewModel.uiState.value.posture)
        }
    }

    @Test
    fun sensorIsNotRegisteredWhileTheScreenIsPaused() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.start("PAM")
            runCurrent()

            assertEquals(0, sensor.subscribers)
            assertNull(viewModel.uiState.value.posture)
        }
    }

    @Test
    fun runningSessionOnAResumedScreenRegistersTheSensor() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()

            assertEquals(1, sensor.subscribers)
            assertEquals(PhonePosture.WAITING, viewModel.uiState.value.posture)
        }
    }

    @Test
    fun postureFollowsTheSensor() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()

            sensor.hold(faceDown = true, millis = 2_000)
            runCurrent()
            assertEquals(PhonePosture.FACE_DOWN, viewModel.uiState.value.posture)

            sensor.hold(faceDown = false, millis = 2_000)
            runCurrent()
            assertEquals(PhonePosture.PICKED_UP, viewModel.uiState.value.posture)
        }
    }

    @Test
    fun pausingTheScreenUnregistersTheSensor() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()
            viewModel.onScreenPaused()
            runCurrent()

            assertEquals(0, sensor.subscribers)
            assertNull(viewModel.uiState.value.posture)
        }
    }

    @Test
    fun finishingTheSessionUnregistersTheSensor() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()
            viewModel.finish()
            runCurrent()

            assertEquals(0, sensor.subscribers)
            assertNull(viewModel.uiState.value.posture)
        }
    }

    @Test
    fun discardingTheSessionUnregistersTheSensor() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()
            viewModel.discard()
            runCurrent()

            assertEquals(0, sensor.subscribers)
        }
    }

    @Test
    fun aPickupIsStoredOnTheRunningSession() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()

            sensor.hold(faceDown = true, millis = 2_000)
            sensor.hold(faceDown = false, millis = 2_000)
            sensor.hold(faceDown = true, millis = 2_000)
            runCurrent()

            assertEquals(1, repository.sessions.first().single().pickups)
            assertEquals(1, viewModel.uiState.value.running?.pickups)
            assertEquals(PhonePosture.FACE_DOWN, viewModel.uiState.value.posture)
        }
    }

    @Test
    fun liftingThePhoneToFinishStoresNoPickup() = runTest(testDispatcher) {
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()

            sensor.hold(faceDown = true, millis = 2_000)
            sensor.hold(faceDown = false, millis = 2_000)
            runCurrent()
            viewModel.finish()
            runCurrent()

            assertEquals(0, repository.sessions.first().single().pickups)
        }
    }

    @Test
    fun deviceWithoutAnAccelerometerShowsNoPosture() = runTest(testDispatcher) {
        sensor = FakeMotionSensor(available = false)
        runWithViewModel { viewModel ->
            viewModel.onScreenResumed()
            viewModel.start("PAM")
            runCurrent()

            assertEquals(0, sensor.subscribers)
            assertNull(viewModel.uiState.value.posture)
        }
    }
}
