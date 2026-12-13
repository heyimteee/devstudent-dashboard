package com.devstudent.feature.technews.viewmodel

import com.devstudent.feature.technews.model.Article

val DEFAULT_KEYWORDS = listOf("AI", "Android", "Go", "Kotlin", "Google", "Apple", "Microsoft", "OpenAI")

data class TechNewsUiState(
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    /** Semua artikel hasil fetch (50 teratas), belum difilter. */
    val allArticles: List<Article> = emptyList(),
    val filteredArticles: List<Article> = emptyList(),
    val keywords: List<String> = DEFAULT_KEYWORDS,
    val selectedKeywords: Set<String> = DEFAULT_KEYWORDS.toSet(),
)