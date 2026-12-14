package com.devstudent.feature.holidaycountdown.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.holidaycountdown.model.CountryOption
import com.devstudent.feature.holidaycountdown.model.HolidayCountdownRepository
import com.devstudent.feature.holidaycountdown.model.HolidayRoute
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

class HolidayCountdownViewModel(
    private val repository: HolidayCountdownRepository = HolidayCountdownRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(HolidayCountdownUiState())
    val uiState: StateFlow<HolidayCountdownUiState> = _uiState.asStateFlow()

    private val _currentAccelerationG = MutableStateFlow(1.0f)
    val currentAccelerationG: StateFlow<Float> = _currentAccelerationG.asStateFlow()

    private var loadJob: Job? = null

    init {
        loadHolidays()
    }

    fun onCountrySelected(country: CountryOption) {
        if (_uiState.value.selectedCountry == country) return
        _uiState.update {
            it.copy(
                selectedCountry = country,
                pinnedHolidayId = null,
                shakeFeedbackMessage = null
            )
        }
        loadHolidays()
    }

    fun onYearSelected(year: Int) {
        if (_uiState.value.selectedYear == year) return
        _uiState.update {
            it.copy(
                selectedYear = year,
                pinnedHolidayId = null,
                shakeFeedbackMessage = null
            )
        }
        loadHolidays()
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun onToggleShowPastHolidays() {
        _uiState.update { it.copy(showPastHolidays = !it.showPastHolidays) }
    }

    fun onHolidayClicked(holidayId: String) {
        _uiState.update { it.copy(route = HolidayRoute.Detail(holidayId)) }
    }

    fun onNavigateBack() {
        _uiState.update { it.copy(route = HolidayRoute.Overview) }
    }

    fun onTogglePinHoliday(holidayId: String) {
        _uiState.update { state ->
            val nextPinned = if (state.pinnedHolidayId == holidayId) null else holidayId
            state.copy(pinnedHolidayId = nextPinned)
        }
    }

    fun onSensorAvailabilityUpdated(available: Boolean) {
        _uiState.update { it.copy(isSensorAvailable = available) }
    }

    fun onAccelerationUpdated(gForce: Float) {
        _currentAccelerationG.value = gForce
    }

    fun onShakeDetected() {
        loadHolidays(triggeredByShake = true)
    }

    fun onDismissShakeFeedback() {
        _uiState.update { it.copy(shakeFeedbackMessage = null) }
    }

    fun loadHolidays(triggeredByShake: Boolean = false) {
        loadJob?.cancel()
        val year = _uiState.value.selectedYear
        val countryCode = _uiState.value.selectedCountry.code

        loadJob = viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null,
                    shakeFeedbackMessage = if (triggeredByShake) null else it.shakeFeedbackMessage
                )
            }

            try {
                val result = repository.getHolidayBoardData(
                    year = year,
                    countryCode = countryCode
                )

                result.onSuccess { boardData ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            holidays = boardData.holidays,
                            closestHoliday = boardData.closestHoliday,
                            errorMessage = null,
                            shakeFeedbackMessage = if (triggeredByShake) {
                                "Holidays refreshed via shake sensor!"
                            } else {
                                state.shakeFeedbackMessage
                            }
                        )
                    }
                }.onFailure { throwable ->
                    _uiState.update { state ->
                        state.copy(
                            isLoading = false,
                            errorMessage = formatErrorMessage(throwable)
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        errorMessage = formatErrorMessage(e)
                    )
                }
            }
        }
    }

    private fun formatErrorMessage(throwable: Throwable): String {
        return when (throwable) {
            is IOException -> "No internet connection. Please check your network and try again."
            is HttpException -> "Holiday service returned error ${throwable.code()}. Please try again."
            else -> throwable.localizedMessage ?: "Failed to load public holidays."
        }
    }

    class Factory(
        private val repository: HolidayCountdownRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(HolidayCountdownViewModel::class.java)) {
                return HolidayCountdownViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}