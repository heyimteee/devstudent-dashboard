package com.devstudent.feature.focustimeanalysis.viewmodel

// ============================================================================
//  UI STATE (Tristan)
// ============================================================================
//  One immutable snapshot of everything the screen needs to draw.
//  The ViewModel exposes it as a StateFlow; when a new copy is emitted,
//  Compose recomposes the screen.
//
//  Add your own fields (loading flag, error message, processed results...).
//  Keep them as `val` and use `copy(...)` in the ViewModel to update.
// ============================================================================

/** State rendered by the Focus Time Analytics screen. */
data class FocusTimeAnalysisUiState(
    // TODO(Tristan): add your fields, e.g.
    // val isLoading: Boolean = false,
    // val errorMessage: String? = null,
    val placeholder: Unit = Unit,
)
