package com.devstudent.feature.githubtrends.viewmodel

// ============================================================================
//  UI STATE (Surya)
// ============================================================================
//  One immutable snapshot of everything the screen needs to draw.
//  The ViewModel exposes it as a StateFlow; when a new copy is emitted,
//  Compose recomposes the screen.
//
//  Add your own fields (loading flag, error message, processed results...).
//  Keep them as `val` and use `copy(...)` in the ViewModel to update.
// ============================================================================

/** State rendered by the Repo Trend Analyzer screen. */
data class GithubTrendsUiState(
    // TODO(Surya): add your fields, e.g.
    // val isLoading: Boolean = false,
    // val errorMessage: String? = null,
    val placeholder: Unit = Unit,
)
