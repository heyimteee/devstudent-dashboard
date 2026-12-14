package com.devstudent.feature.focustimeanalysis.viewmodel

import android.content.pm.ApplicationInfo
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.devstudent.feature.focustimeanalysis.model.FocusTimeDependencies
import com.devstudent.feature.focustimeanalysis.model.Session
import com.devstudent.feature.focustimeanalysis.model.SessionRepository
import com.devstudent.feature.focustimeanalysis.model.analysis.DayTotal
import com.devstudent.feature.focustimeanalysis.model.analysis.SessionSlicer
import com.devstudent.feature.focustimeanalysis.model.demo.DemoDataSeeder
import com.devstudent.feature.focustimeanalysis.model.midnightTicks
import com.devstudent.feature.focustimeanalysis.model.sensor.AccelerometerSensor
import com.devstudent.feature.focustimeanalysis.model.sensor.FaceDownDetector
import com.devstudent.feature.focustimeanalysis.model.sensor.MotionSensor
import com.devstudent.feature.focustimeanalysis.model.sensor.PhonePosture
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class TrackViewModel(
    private val repository: SessionRepository,
    private val clock: Clock,
    private val demoSeeder: DemoDataSeeder?,
    private val motionSensor: MotionSensor? = null,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val zone: ZoneId = clock.zone
    private val now = MutableStateFlow(clock.millis())
    private val sessions: StateFlow<List<Session>> = repository.sessions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())
    private val screenResumed = MutableStateFlow(false)
    private val posture = MutableStateFlow<PhonePosture?>(null)
    private var ticker: Job? = null

    val uiState: StateFlow<TrackUiState> = combine(sessions, now, posture, ::buildState)
        .flowOn(computeDispatcher)
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = TrackUiState(zone = zone, demoEnabled = demoSeeder != null),
        )

    init {
        viewModelScope.launch {
            sessions.collect { list -> syncTicker(list.any(Session::isRunning)) }
        }
        viewModelScope.launch {
            midnightTicks(clock).collect { instant -> now.value = instant.toEpochMilli() }
        }
        viewModelScope.launch {
            val runningId = sessions
                .map { list -> list.firstOrNull(Session::isRunning)?.id }
                .distinctUntilChanged()
            combine(screenResumed, runningId) { resumed, id -> id.takeIf { resumed } }
                .distinctUntilChanged()
                .collectLatest(::trackPosture)
        }
    }

    fun refresh() {
        now.value = clock.millis()
    }

    fun onScreenResumed() {
        screenResumed.value = true
    }

    fun onScreenPaused() {
        screenResumed.value = false
    }

    fun start(title: String) {
        val cleanTitle = title.trim()
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            repository.start(cleanTitle, clock.instant())
            now.value = clock.millis()
        }
    }

    fun finish() {
        val running = sessions.value.firstOrNull(Session::isRunning) ?: return
        viewModelScope.launch {
            repository.finish(running.id, clock.instant())
            now.value = clock.millis()
        }
    }

    fun discard() {
        val running = sessions.value.firstOrNull(Session::isRunning) ?: return
        viewModelScope.launch { repository.discard(running.id) }
    }

    fun seedDemoData() {
        val seeder = demoSeeder ?: return
        viewModelScope.launch {
            repository.replaceAll(seeder.generate(clock.instant(), clock.zone))
            now.value = clock.millis()
        }
    }

    private suspend fun trackPosture(sessionId: Long?) {
        val sensor = motionSensor
        if (sessionId == null || sensor == null || !sensor.available) {
            posture.value = null
            return
        }
        val detector = FaceDownDetector()
        posture.value = detector.posture
        sensor.samples()
            .map(detector::update)
            .flowOn(computeDispatcher)
            .collect { update ->
                posture.value = update.posture
                if (update.pickup) repository.recordPickup(sessionId)
            }
    }

    private fun syncTicker(running: Boolean) {
        if (running && ticker == null) {
            ticker = viewModelScope.launch {
                while (isActive) {
                    now.value = clock.millis()
                    delay(1_000)
                }
            }
        } else if (!running) {
            ticker?.cancel()
            ticker = null
        }
    }

    private fun buildState(sessions: List<Session>, nowMillis: Long, posture: PhonePosture?): TrackUiState {
        val instant = Instant.ofEpochMilli(nowMillis)
        val today = instant.atZone(zone).toLocalDate()
        val running = sessions.firstOrNull(Session::isRunning)
        val windowStart = today.minusDays(6).atStartOfDay(zone).toInstant()
        val visible = sessions.filter { session ->
            val finish = session.end ?: instant
            finish.isAfter(windowStart) && session.start.isBefore(finish)
        }
        val slices = visible.flatMap { session ->
            SessionSlicer.slices(session, instant, zone).map { slice -> slice to session }
        }
        val byDate = slices.groupBy({ it.first.date }, { it })

        val todaySlices = byDate[today].orEmpty()
        val todayTotal = todaySlices.fold(Duration.ZERO) { acc, entry -> acc + entry.first.duration }
        val todayCount = todaySlices.map { it.second.id }.distinct().size

        val lastSevenDays = (6 downTo 0).map { offset ->
            val date = today.minusDays(offset.toLong())
            DayTotal(
                date = date,
                duration = byDate[date].orEmpty().fold(Duration.ZERO) { acc, entry -> acc + entry.first.duration },
            )
        }

        val history = (0..6L).mapNotNull { offset ->
            val date = today.minusDays(offset)
            val entries = byDate[date].orEmpty()
                .groupBy { it.second.id }
                .map { (_, group) ->
                    HistoryEntry(
                        session = group.first().second,
                        duration = group.fold(Duration.ZERO) { acc, entry -> acc + entry.first.duration },
                    )
                }
                .sortedByDescending { it.session.start }
            if (entries.isEmpty()) {
                null
            } else {
                DayHistory(
                    date = date,
                    total = entries.fold(Duration.ZERO) { acc, entry -> acc + entry.duration },
                    entries = entries,
                )
            }
        }

        return TrackUiState(
            running = running,
            elapsed = running?.durationAt(instant) ?: Duration.ZERO,
            posture = posture.takeIf { running != null },
            todayTotal = todayTotal,
            todayCount = todayCount,
            lastSevenDays = lastSevenDays,
            history = history,
            today = today,
            zone = zone,
            demoEnabled = demoSeeder != null,
            loaded = true,
        )
    }

    companion object {

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = requireNotNull(this[APPLICATION_KEY])
                val debuggable = application.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE != 0
                TrackViewModel(
                    repository = FocusTimeDependencies.sessions(application),
                    clock = Clock.systemDefaultZone(),
                    demoSeeder = if (debuggable) DemoDataSeeder() else null,
                    motionSensor = AccelerometerSensor(application),
                )
            }
        }
    }
}
