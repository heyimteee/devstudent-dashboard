package com.devstudent.feature.weatherconditions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.weatherconditions.BuildConfig
import com.devstudent.feature.weatherconditions.model.WeatherConditionsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class WeatherConditionsViewModel : ViewModel() {

    private val repository = WeatherConditionsRepository()

    private val _uiState = MutableStateFlow(WeatherConditionsUiState())
    val uiState: StateFlow<WeatherConditionsUiState> = _uiState.asStateFlow()

    fun onCityChange(city: String) {
        _uiState.update { it.copy(city = city) }
    }

    fun check() {
        val city = _uiState.value.city.trim()
        if (city.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama kota tidak boleh kosong") }
            return
        }
        val key = BuildConfig.OPENWEATHER_API_KEY
        if (key.isBlank()) {
            _uiState.update {
                it.copy(errorMessage = "API key missing. Tambahkan OPENWEATHER_API_KEY di local.properties")
            }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val slots = repository.getSlots(city, key)
                _uiState.update {
                    it.copy(isLoading = false, slots = slots, advice = buildAdvice(slots))
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = "Gagal memuat cuaca: ${e.message}")
                }
            }
        }
    }
}