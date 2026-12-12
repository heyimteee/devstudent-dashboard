package com.devstudent.feature.githubtrends.viewmodel

import com.devstudent.feature.githubtrends.model.remote.LanguageTrend

data class GithubTrendsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val languageTrends: List<LanguageTrend> = emptyList(),
    val lastUpdated: String? = null,
    val showSuccessMessage: Boolean = false,
    val isUsingCachedData: Boolean = false,
    val offlineMessage: String? = null,
)