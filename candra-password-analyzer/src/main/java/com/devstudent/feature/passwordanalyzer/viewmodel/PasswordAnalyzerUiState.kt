package com.devstudent.feature.passwordanalyzer.viewmodel

import com.devstudent.feature.passwordanalyzer.model.PasswordAnalyzerResult

// ============================================================================
//  UI STATE (Candra)
// ============================================================================
//  One immutable snapshot of everything the screen needs to draw.
//  The ViewModel exposes it as a StateFlow; when a new copy is emitted,
//  Compose recomposes the screen.
//
//  Add your own fields (loading flag, error message, processed results...).
//  Keep them as `val` and use `copy(...)` in the ViewModel to update.
// ============================================================================

/** State rendered by the Password Entropy Analyzer screen. */
data class PasswordAnalyzerUiState(
    val passwordInput: String = "",
    val isPasswordVisible: Boolean = false,
    val isLoading: Boolean = false,
    val isAnalyzing: Boolean = false,
    val errorMessage: String? = null,
    val result: PasswordAnalyzerResult = PasswordAnalyzerResult()
)