package com.devstudent.feature.focustimeanalysis.viewmodel

import androidx.lifecycle.viewModelScope
import com.devstudent.feature.focustimeanalysis.model.FakeSessionRepository
import com.devstudent.feature.focustimeanalysis.model.MutableClock
import com.devstudent.feature.focustimeanalysis.model.Session
import com.devstudent.feature.focustimeanalysis.model.analysis.AnalysisPeriod
import com.devstudent.feature.focustimeanalysis.model.millisUntilNextDay
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class InsightsViewModelTest {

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

    private fun TestScope.insightsStateInBackground(viewModel: InsightsViewModel) {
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

    private fun createViewModel(): InsightsViewModel = InsightsViewModel(
        repository = repository,
        clock = clock,
        computeDispatcher = testDispatcher,
    )

    @Test
    fun initialPeriodIsWeek() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        insightsStateInBackground(viewModel)
        try {
            val state = viewModel.uiState.value
            assertEquals(AnalysisPeriod.WEEK, state.period)
            assertTrue(state.loaded)
            assertEquals(today, state.today)
            assertEquals(Duration.ZERO, requireNotNull(state.report).total)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun selectMonthPeriodProducesMonthReportFromSameSessions() = runTest(testDispatcher) {
        repository.replaceAll(
            listOf(
                finishedSession("Early March", "2026-03-04T09:00:00", "2026-03-04T10:00:00"),
                finishedSession("This week", "2026-03-18T09:00:00", "2026-03-18T09:30:00"),
            ),
        )
        val viewModel = createViewModel()
        insightsStateInBackground(viewModel)
        try {
            assertEquals(AnalysisPeriod.WEEK, viewModel.uiState.value.period)
            assertEquals(Duration.ofMinutes(30), requireNotNull(viewModel.uiState.value.report).total)
            assertEquals(1, requireNotNull(viewModel.uiState.value.report).sessionCount)

            viewModel.selectPeriod(AnalysisPeriod.MONTH)
            runCurrent()

            val state = viewModel.uiState.value
            assertEquals(AnalysisPeriod.MONTH, state.period)
            val report = requireNotNull(state.report)
            assertEquals(Duration.ofMinutes(90), report.total)
            assertEquals(Duration.ofMinutes(90), report.monthTotal)
            assertEquals(Duration.ofMinutes(30), report.weekTotal)
            assertEquals(2, report.sessionCount)
            assertEquals(2, report.activeDays)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun emptyHistoryProducesZeroTotalReportThatIsLoaded() = runTest(testDispatcher) {
        val viewModel = createViewModel()
        insightsStateInBackground(viewModel)
        try {
            val state = viewModel.uiState.value
            assertTrue(state.loaded)
            val report = requireNotNull(state.report)
            assertEquals(Duration.ZERO, report.total)
            assertEquals(0, report.sessionCount)
            assertEquals(0, report.activeDays)
            assertEquals(Duration.ZERO, report.dailyAverage)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun runningSessionKeepsCountingWhenClockAdvancesAndPeriodSwitches() = runTest(testDispatcher) {
        repository.start("PAM", at("2026-03-20T09:00:00"))
        val viewModel = createViewModel()
        insightsStateInBackground(viewModel)
        try {
            assertEquals(AnalysisPeriod.WEEK, viewModel.uiState.value.period)
            assertEquals(Duration.ofHours(1), requireNotNull(viewModel.uiState.value.report).total)

            clock.advance(Duration.ofMinutes(15))
            viewModel.selectPeriod(AnalysisPeriod.MONTH)
            runCurrent()

            val state = viewModel.uiState.value
            assertEquals(AnalysisPeriod.MONTH, state.period)
            val report = requireNotNull(state.report)
            assertEquals(Duration.ofMinutes(75), report.total)
            assertEquals(Duration.ofMinutes(75), report.monthTotal)
            assertEquals(Duration.ofMinutes(75), requireNotNull(report.longestSession).duration)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }

    @Test
    fun crossingLocalMidnightRecomputesToday() = runTest(testDispatcher) {
        repository.replaceAll(
            listOf(
                finishedSession("Today work", "2026-03-20T09:00:00", "2026-03-20T09:30:00"),
            ),
        )
        val viewModel = createViewModel()
        insightsStateInBackground(viewModel)
        try {
            assertEquals(today, viewModel.uiState.value.today)
            assertEquals(Duration.ofMinutes(30), requireNotNull(viewModel.uiState.value.report).total)

            val untilMidnight = millisUntilNextDay(clock)
            advanceClockAndTimeBy(Duration.ofMillis(untilMidnight))

            val state = viewModel.uiState.value
            assertTrue(state.loaded)
            assertEquals(LocalDate.of(2026, 3, 21), state.today)
            assertEquals(Duration.ofMinutes(30), requireNotNull(state.report).total)
        } finally {
            viewModel.viewModelScope.cancel()
        }
    }
}
