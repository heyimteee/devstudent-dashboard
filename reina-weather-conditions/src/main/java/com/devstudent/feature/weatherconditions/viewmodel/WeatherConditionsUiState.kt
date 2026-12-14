package com.devstudent.feature.weatherconditions.viewmodel

import com.devstudent.feature.weatherconditions.model.WeatherSlot

/** State rendered by the Commute & Rain Advisor screen. */
data class WeatherConditionsUiState(
    val city: String = "Malang",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val advice: CommuteAdvice? = null,
    val slots: List<WeatherSlot> = emptyList(),
)