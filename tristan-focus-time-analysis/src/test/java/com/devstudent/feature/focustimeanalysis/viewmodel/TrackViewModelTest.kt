package com.devstudent.feature.focustimeanalysis.viewmodel

import androidx.lifecycle.viewModelScope
import com.devstudent.feature.focustimeanalysis.model.FakeSessionRepository
import com.devstudent.feature.focustimeanalysis.model.MutableClock
import com.devstudent.feature.focustimeanalysis.model.Session
import com.devstudent.feature.focustimeanalysis.model.millisUntilNextDay
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TrackViewModelTest {

    private val zone: ZoneId = ZoneId.of("Asia/Jakarta")
    private val startInstant: Instant = Instant.parse("2026-03-20T03:00:00Z")
    private val today: LocalDate = LocalDate.of(2026, 3, 20)
    private val testDispatcher = StandardTestDispatcher()
    private lateinit var clock: MutableClock
    private lateinit var repository: FakeSessionRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        clock = MutableClock(startInstant, zone)
        repository = FakeSessionRepository()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun TestScope.advanceClockAndTimeBy(duration: Duration) {
        clock.advance(duration)
        advanceTimeBy(duration.toMillis())
        runCurrent()
    }

    private fun TestScope.trackStateInBackground(viewModel: TrackViewModel) {
        backgroundScope.launch { viewModel.uiState.collect {} }
        runCurrent()
    }

    private fun at(dateTime: String): Instant = LocalDateTime.parse(dateTime).atZone(zone).toInstant()

    private fun finishedSession(title: String, start: String, end: String): Session = Session(
        id = 0,
        title = title,
        start = at(start),
        end = at(end),
    )

    private fun createViewModel(): TrackViewModel = TrackViewModel(
        repository = repository,
        clock = clock,
        demoSeeder = null,
        computeDispatcher = testDispatcher,
    )

    @Test
    fun initialStateHasNothingRunning() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            val state = viewModel.uiState.value
            assertTrue(state.loaded)
            assertNull(state.running)
            assertEquals(Duration.ZERO, state.elapsed)
            assertEquals(Duration.ZERO, state.todayTotal)
            assertEquals(0, state.todayCount)
            assertEquals(today, state.today)
            assertTrue(state.history.isEmpty())
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun startWithBlankTitleIsIgnored() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("   ")
            runCurrent()

            assertNull(viewModel.uiState.value.running)
            assertEquals(emptyList<Session>(), repository.sessions.first())
            assertEquals(Duration.ZERO, viewModel.uiState.value.todayTotal)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun startCreatesRunningSessionWithElapsedFromStoredStart() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("PAM")
            runCurrent()
            advanceClockAndTimeBy(Duration.ofSeconds(42))

            val running = requireNotNull(viewModel.uiState.value.running)
            assertEquals("PAM", running.title)
            assertEquals(startInstant, running.start)
            assertEquals(Duration.ofSeconds(42), viewModel.uiState.value.elapsed)
            assertEquals(Duration.between(running.start, clock.instant()), viewModel.uiState.value.elapsed)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun elapsedGrowsSecondBySecondAsClockAndVirtualTimeAdvance() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("PAM")
            runCurrent()
            assertEquals(Duration.ZERO, viewModel.uiState.value.elapsed)

            advanceClockAndTimeBy(Duration.ofSeconds(1))
            assertEquals(Duration.ofSeconds(1), viewModel.uiState.value.elapsed)

            advanceClockAndTimeBy(Duration.ofSeconds(1))
            assertEquals(Duration.ofSeconds(2), viewModel.uiState.value.elapsed)

            advanceClockAndTimeBy(Duration.ofSeconds(3))
            assertEquals(Duration.ofSeconds(5), viewModel.uiState.value.elapsed)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun finishStopsTimerAndFinishedTimeCountsInTodayAndHistory() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("PAM")
            runCurrent()
            advanceClockAndTimeBy(Duration.ofMinutes(2))
            viewModel.finish()
            runCurrent()

            val state = viewModel.uiState.value
            assertNull(state.running)
            assertEquals(Duration.ZERO, state.elapsed)
            assertEquals(Duration.ofMinutes(2), state.todayTotal)
            assertEquals(1, state.todayCount)

            val todayHistory = state.history.single()
            assertEquals(today, todayHistory.date)
            assertEquals(Duration.ofMinutes(2), todayHistory.total)
            val entry = todayHistory.entries.single()
            assertEquals("PAM", entry.session.title)
            assertEquals(Duration.ofMinutes(2), entry.duration)
            assertEquals(clock.instant(), entry.session.end)

            advanceClockAndTimeBy(Duration.ofMinutes(1))
            assertNull(viewModel.uiState.value.running)
            assertEquals(Duration.ZERO, viewModel.uiState.value.elapsed)
            assertEquals(Duration.ofMinutes(2), viewModel.uiState.value.todayTotal)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun discardRemovesRunningSession() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("PAM")
            runCurrent()
            advanceClockAndTimeBy(Duration.ofSeconds(30))
            viewModel.discard()
            runCurrent()

            assertNull(viewModel.uiState.value.running)
            assertEquals(Duration.ZERO, viewModel.uiState.value.elapsed)
            assertEquals(Duration.ZERO, viewModel.uiState.value.todayTotal)
            assertTrue(viewModel.uiState.value.history.isEmpty())
            assertEquals(emptyList<Session>(), repository.sessions.first())
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun startingAnotherSessionClosesThePreviousRunningSession() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("First")
            runCurrent()
            advanceClockAndTimeBy(Duration.ofMinutes(1))
            viewModel.start("Second")
            runCurrent()

            val stored = repository.sessions.first()
            assertEquals(2, stored.size)
            val first = stored.single { session -> session.title == "First" }
            val second = stored.single { session -> session.title == "Second" }
            assertEquals(at("2026-03-20T10:01:00"), first.end)
            assertTrue(second.isRunning)
            assertEquals(at("2026-03-20T10:01:00"), second.start)

            assertEquals("Second", viewModel.uiState.value.running?.title)
            assertEquals(Duration.ZERO, viewModel.uiState.value.elapsed)
            assertEquals(Duration.ofMinutes(1), viewModel.uiState.value.todayTotal)

            advanceClockAndTimeBy(Duration.ofSeconds(30))
            assertEquals(Duration.ofSeconds(30), viewModel.uiState.value.elapsed)
            assertEquals(Duration.ofSeconds(90), viewModel.uiState.value.todayTotal)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun historyGroupsByLocalDayAndIncludesOnlyLastSevenDays() = runTest(testDispatcher) {
        repository.replaceAll(
            listOf(
                finishedSession("Today work", "2026-03-20T09:00:00", "2026-03-20T09:30:00"),
                finishedSession("Today early", "2026-03-20T07:00:00", "2026-03-20T07:15:00"),
                finishedSession("Yesterday work", "2026-03-19T09:00:00", "2026-03-19T10:00:00"),
                finishedSession("Six days ago", "2026-03-14T09:00:00", "2026-03-14T09:15:00"),
                finishedSession("Seven days ago", "2026-03-13T09:00:00", "2026-03-13T10:00:00"),
            ),
        )
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            val state = viewModel.uiState.value
            assertEquals(
                listOf(LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 19), LocalDate.of(2026, 3, 14)),
                state.history.map { dayHistory -> dayHistory.date },
            )
            assertEquals(Duration.ofMinutes(45), state.todayTotal)
            assertEquals(2, state.todayCount)
            assertEquals(Duration.ofMinutes(45), state.history[0].total)
            assertEquals(
                listOf("Today work", "Today early"),
                state.history[0].entries.map { entry -> entry.session.title },
            )
            assertEquals(Duration.ofHours(1), state.history[1].total)
            assertEquals(Duration.ofMinutes(15), state.history[2].total)

            val titles = state.history.flatMap { dayHistory ->
                dayHistory.entries.map { entry -> entry.session.title }
            }
            assertTrue("Seven days ago" !in titles)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun lastSevenDaysHasSevenEntriesEndingToday() = runTest(testDispatcher) {
        repository.replaceAll(
            listOf(
                finishedSession("Today work", "2026-03-20T09:00:00", "2026-03-20T09:30:00"),
                finishedSession("Yesterday work", "2026-03-19T09:00:00", "2026-03-19T10:00:00"),
            ),
        )
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            val lastSevenDays = viewModel.uiState.value.lastSevenDays
            assertEquals(7, lastSevenDays.size)
            assertEquals(LocalDate.of(2026, 3, 14), lastSevenDays.first().date)
            assertEquals(today, lastSevenDays.last().date)
            assertEquals(
                (0L..6L).map { offset -> LocalDate.of(2026, 3, 14).plusDays(offset) },
                lastSevenDays.map { dayTotal -> dayTotal.date },
            )
            assertEquals(Duration.ofMinutes(30), lastSevenDays.last().duration)
            assertEquals(Duration.ofHours(1), lastSevenDays[5].duration)
            assertTrue(lastSevenDays.dropLast(2).all { dayTotal -> dayTotal.duration == Duration.ZERO })
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun crossingLocalMidnightMovesTodayToNextDayAndResetsDayTotal() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        trackStateInBackground(viewModel)
        try {
            viewModel.start("PAM")
            runCurrent()
            advanceClockAndTimeBy(Duration.ofMinutes(10))
            viewModel.finish()
            runCurrent()
            assertEquals(today, viewModel.uiState.value.today)
            assertEquals(Duration.ofMinutes(10), viewModel.uiState.value.todayTotal)

            val untilMidnight = millisUntilNextDay(clock)
            advanceClockAndTimeBy(Duration.ofMillis(untilMidnight))

            val state = viewModel.uiState.value
            assertEquals(LocalDate.of(2026, 3, 21), state.today)
            assertEquals(Duration.ZERO, state.todayTotal)
            assertEquals(0, state.todayCount)
            assertEquals(LocalDate.of(2026, 3, 21), state.lastSevenDays.last().date)
            assertEquals(Duration.ZERO, state.lastSevenDays.last().duration)
            assertEquals(LocalDate.of(2026, 3, 20), state.lastSevenDays[5].date)
            assertEquals(Duration.ofMinutes(10), state.lastSevenDays[5].duration)
            assertNotNull(state.history.singleOrNull { dayHistory -> dayHistory.date == today })
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
