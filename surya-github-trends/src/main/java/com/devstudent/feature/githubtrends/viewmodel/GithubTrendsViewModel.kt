package com.devstudent.feature.githubtrends.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.githubtrends.model.GithubTrendsRepository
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
            val hasExistingData = _uiState.value.languageTrends.isNotEmpty()
            _uiState.update { it.copy(isLoading = true, errorMessage = null, showSuccessMessage = false, offlineMessage = null) }

            val result = repository.fetchTodaysTrends()

            when (result) {
                is GithubTrendsRepository.Result.Success -> {
                    val trends = result.data
                    val now = LocalDateTime.now()
                    val formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy HH:mm:ss")
                    val isFirstLoad = _uiState.value.languageTrends.isEmpty()
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            languageTrends = trends,
                            lastUpdated = now.format(formatter),
                            errorMessage = if (trends.isEmpty()) "No trending repositories today" else null,
                            showSuccessMessage = !isFirstLoad,
                            isUsingCachedData = false,
                            offlineMessage = null,
                        )
                    }
                }
                is GithubTrendsRepository.Result.Error -> {
                    val hasData = _uiState.value.languageTrends.isNotEmpty()
                    val isOffline = result.message.contains("internet connection", ignoreCase = true)
                    val isRateLimited = result.message.contains("rate limit", ignoreCase = true)
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = if (hasData) null else result.message,
                            showSuccessMessage = false,
                            isUsingCachedData = hasData,
                            offlineMessage = if (hasData && (isOffline || isRateLimited)) "You are offline. Showing cached data from ${_uiState.value.lastUpdated}" else null,
                        )
                    }
                }
            }
        }
    }
}