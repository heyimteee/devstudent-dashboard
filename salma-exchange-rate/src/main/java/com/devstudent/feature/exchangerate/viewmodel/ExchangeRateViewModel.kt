
package com.devstudent.feature.exchangerate.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.exchangerate.model.ExchangeRateRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.roundToLong

/**
 * Holds state and business logic for the Tech Subscriptions Converter.
 */
class ExchangeRateViewModel : ViewModel() {

    // Repository untuk mengambil data kurs dari API
    private val repository = ExchangeRateRepository()

    // Menyimpan kondisi awal UI
    private val _uiState = MutableStateFlow(
        ExchangeRateUiState(isLoading = true)
    )

    // State yang dapat dibaca oleh UI
    val uiState: StateFlow<ExchangeRateUiState> =
        _uiState.asStateFlow()

    // Dipanggil otomatis ketika ViewModel dibuat
    init {
        refresh()
    }

    // Mengambil kurs terbaru dari API
    fun refresh() {

        viewModelScope.launch {

            // Menampilkan kondisi loading
            _uiState.update {
                it.copy(
                    isLoading = true,
                    errorMessage = null
                )
            }

            try {

                // Meminta data kurs kepada Repository
                val exchangeRate = repository.getUsdToIdr()

                // Menghitung harga langganan dalam Rupiah
                _uiState.update { currentState ->

                    val convertedSubscriptions: List<DeveloperSubscription> =
                        currentState.subscriptions.map { subscription ->

                            subscription.copy(
                                monthlyPriceIdr = (
                                        subscription.monthlyPriceUsd *
                                                exchangeRate.usdToIdr
                                        ).roundToLong().toDouble()
                            )
                        }

                    // Memperbarui seluruh data UI
                    currentState.copy(
                        isLoading = false,
                        errorMessage = null,
                        usdToIdrRate = exchangeRate.usdToIdr,
                        lastUpdatedUtc = exchangeRate.lastUpdatedUtc,
                        subscriptions = convertedSubscriptions
                    )
                }

            } catch (exception: CancellationException) {

                // Mempertahankan mekanisme pembatalan Coroutine
                throw exception

            } catch (exception: Exception) {

                // Menampilkan pesan ketika pengambilan data gagal
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = exception.message
                            ?: "Failed to load exchange rate."
                    )
                }
            }
        }
    }
}
