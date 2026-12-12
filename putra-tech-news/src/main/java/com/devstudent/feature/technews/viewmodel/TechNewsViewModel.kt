package com.devstudent.feature.technews.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.technews.model.Article
import com.devstudent.feature.technews.model.TechNewsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Holds state and business logic for the Tech News Keyword Filter feature. */
class TechNewsViewModel : ViewModel() {

    private val repository = TechNewsRepository()

    private val _uiState = MutableStateFlow(TechNewsUiState())

    /** Read-only state observed by the screen. */
    val uiState: StateFlow<TechNewsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    /** Intent: ambil ulang berita dari API. */
    fun load() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val articles = repository.fetchTopTechNews()
                _uiState.update { state ->
                    state.copy(
                        isLoading = false,
                        allArticles = articles,
                        filteredArticles = filterByKeywords(articles, state.selectedKeywords),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Gagal memuat berita: ${e.message ?: "periksa koneksi internet"}",
                    )
                }
            }
        }
    }

    /** Intent: nyalakan/matikan satu keyword, lalu filter ulang. */
    fun toggleKeyword(keyword: String) {
        _uiState.update { state ->
            val newSelected = if (keyword in state.selectedKeywords) {
                state.selectedKeywords - keyword
            } else {
                state.selectedKeywords + keyword
            }
            state.copy(
                selectedKeywords = newSelected,
                filteredArticles = filterByKeywords(state.allArticles, newSelected),
            )
        }
    }
}


fun filterByKeywords(articles: List<Article>, keywords: Set<String>): List<Article> {
    if (keywords.isEmpty()) return emptyList()

    val patterns = keywords.map { keyword ->
        val options = if (keyword.length <= 2) emptySet() else setOf(RegexOption.IGNORE_CASE)
        Regex("\\b${Regex.escape(keyword)}\\b", options)
    }

    return articles.filter { article ->
        val text = "${article.title} ${article.description}"
        patterns.any { it.containsMatchIn(text) }
    }
}
