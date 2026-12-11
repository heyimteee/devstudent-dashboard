package com.devstudent.feature.githubtrends.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.githubtrends.model.GithubTrendsRepository
import com.devstudent.feature.githubtrends.model.remote.LanguageTrend
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

class GithubTrendsViewModel : ViewModel() {

    private val repository = GithubTrendsRepository()

    private val _uiState = MutableStateFlow(GithubTrendsUiState())

    val uiState: StateFlow<GithubTrendsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val result = repository.fetchTodaysTrends()

            when (result) {
                is GithubTrendsRepository.Result.Success -> {
                    val trends = result.data
                    val now = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss")
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            languageTrends = trends,
                            lastUpdated = now.format(formatter),
                            errorMessage = if (trends.isEmpty()) "No trending repositories today" else null
                        )
                    }
                }
                is GithubTrendsRepository.Result.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.message,
                            languageTrends = emptyList()
                        )
                    }
                }
            }
        }
    }
}