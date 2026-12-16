package com.devstudent.feature.weatherconditions.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.weatherconditions.BuildConfig
import com.devstudent.feature.weatherconditions.model.WeatherConditionsRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

class WeatherConditionsViewModel : ViewModel() {

    private val repository = WeatherConditionsRepository()

    private val _uiState = MutableStateFlow(WeatherConditionsUiState())
    val uiState: StateFlow<WeatherConditionsUiState> = _uiState.asStateFlow()

    private var checkJob: Job? = null

    fun onCityChange(city: String) {
        _uiState.update { it.copy(city = city, errorMessage = null) }
    }

    fun check() {
        // Cancel the previous request so an old response cannot overwrite a new one.
        checkJob?.cancel()

        val city = _uiState.value.city.trim()
        if (city.isEmpty()) {
            showError("Nama kota tidak boleh kosong")
            return
        }
        val key = BuildConfig.OPENWEATHER_API_KEY
        if (key.isBlank()) {
            showError("API key missing. Tambahkan OPENWEATHER_API_KEY di local.properties")
            return
        }

        // Clear the previous city's results as soon as a new check starts.
        _uiState.update {
            it.copy(isLoading = true, errorMessage = null, advice = null, slots = emptyList())
        }

        checkJob = viewModelScope.launch {
            try {
                val slots = repository.getSlots(city, key)
                _uiState.update {
                    it.copy(isLoading = false, slots = slots, advice = buildAdvice(slots))
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                showError(
                    when (e.code()) {
                        404 -> "Kota \"$city\" tidak ditemukan"
                        401 -> "API key tidak valid atau belum aktif"
                        else -> "Gagal memuat cuaca (HTTP ${e.code()})"
                    }
                )
            } catch (_: IOException) {
                showError("Tidak ada koneksi internet")
            } catch (e: Exception) {
                showError("Gagal memuat cuaca: ${e.message}")
            }
        }
    }

    private fun showError(message: String) {
        _uiState.update {
            it.copy(isLoading = false, errorMessage = message, advice = null, slots = emptyList())
        }
    }
}