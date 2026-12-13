package com.devstudent.feature.focustimeanalysis.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.devstudent.feature.focustimeanalysis.model.FocusTimeDependencies
import com.devstudent.feature.focustimeanalysis.model.SessionRepository
import com.devstudent.feature.focustimeanalysis.model.analysis.AnalysisPeriod
import com.devstudent.feature.focustimeanalysis.model.analysis.SessionAnalyzer
import com.devstudent.feature.focustimeanalysis.model.midnightTicks
import java.time.Clock
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class InsightsViewModel(
    repository: SessionRepository,
    private val clock: Clock,
    private val computeDispatcher: CoroutineDispatcher = Dispatchers.Default,
) : ViewModel() {

    private val analyzer = SessionAnalyzer(clock.zone)
    private val period = MutableStateFlow(AnalysisPeriod.WEEK)
    private val dayTick = MutableStateFlow(0L)
    private val sessions = repository.sessions
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val uiState: StateFlow<InsightsUiState> = combine(sessions, period, dayTick) { list, selected, _ ->
        val instant = clock.instant()
        val report = withContext(computeDispatcher) {
            analyzer.analyze(list, selected, instant)
        }
        InsightsUiState(
            period = selected,
            today = instant.atZone(clock.zone).toLocalDate(),
            report = report,
            loaded = true,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = InsightsUiState(),
    )

    init {
        viewModelScope.launch {
            midnightTicks(clock).collect { dayTick.update { tick -> tick + 1 } }
        }
    }

    fun selectPeriod(value: AnalysisPeriod) {
        period.value = value
    }

    companion object {

        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val application = requireNotNull(this[APPLICATION_KEY])
                InsightsViewModel(
                    repository = FocusTimeDependencies.sessions(application),
                    clock = Clock.systemDefaultZone(),
                )
            }
        }
    }
}
