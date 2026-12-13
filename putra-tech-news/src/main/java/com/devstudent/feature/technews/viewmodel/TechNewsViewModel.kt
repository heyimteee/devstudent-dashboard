package com.devstudent.feature.technews.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.technews.model.Article
import com.devstudent.feature.technews.model.MissingApiKeyException
import com.devstudent.feature.technews.model.TechNewsRepository
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException

/** Holds state and business logic for the Tech News Keyword Filter feature. */
class TechNewsViewModel : ViewModel() {

    private val repository = TechNewsRepository()

    private val _uiState = MutableStateFlow(TechNewsUiState())

    /** Read-only state observed by the screen. */
    val uiState: StateFlow<TechNewsUiState> = _uiState.asStateFlow()

    init {
        load()
    }

    /** Intent: fetch the news again from the API. */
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
                // Old articles stay in the state; only the error message is set.
                _uiState.update {
                    it.copy(isLoading = false, errorMessage = e.toUserMessage())
                }
            }
        }
    }

    /** Intent: turn one keyword on or off, then filter again. */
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

/** Turns an exception into a short message the user can understand. */
private fun Exception.toUserMessage(): String = when (this) {
    is MissingApiKeyException ->
        "NEWS_API_KEY is missing. Add it to local.properties and sync Gradle."
    is HttpException -> when (code()) {
        401 -> "Invalid API key. Check NEWS_API_KEY in local.properties."
        429 -> "Too many requests. The NewsAPI limit was reached, try again later."
        else -> "Server error (HTTP ${code()}). Please try again."
    }
    is IOException -> "No internet connection. Check your network and try again."
    else -> "Something went wrong. Please try again."
}

/**
 * Core logic of this feature (string manipulation):
 * an article passes if its title or description contains at least one selected
 * keyword as a WHOLE WORD (so "AI" does not match "said"). Keywords of 2 letters
 * or fewer are case-sensitive, so "Go" does not match "let us go".
 */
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