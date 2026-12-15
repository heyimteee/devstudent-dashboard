package com.devstudent.feature.passwordanalyzer.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.devstudent.feature.passwordanalyzer.model.PasswordAnalyzerRepository
import com.devstudent.feature.passwordanalyzer.model.PasswordAnalyzerResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ============================================================================
// VIEWMODEL layer (Candra)
// ============================================================================
// - Holds the UI state (`uiState`) and survives configuration changes.
// - Receives user intents as functions (e.g. `fun refresh()`), asks the
//   model/ layer for data, applies the feature logic, and emits new state.
// - Launch work with `viewModelScope.launch { ... }`. Heavy work / I/O
//   belongs on `Dispatchers.IO` / `Dispatchers.Default` (ideally switched
//   inside the repository with `withContext`).
//
// Need a Context (e.g. for Room)? Change the parent to
// `AndroidViewModel(application)` - `viewModel()` in PasswordAnalyzerMain still works.
// ============================================================================

/** Holds state and business logic for the Password Entropy Analyzer feature. */
class PasswordAnalyzerViewModel @JvmOverloads constructor(
    private val repository: PasswordAnalyzerRepository = PasswordAnalyzerRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(PasswordAnalyzerUiState())

    /** Read-only state observed by the screen. */
    val uiState: StateFlow<PasswordAnalyzerUiState> = _uiState.asStateFlow()

    private var analyzeJob: Job? = null

    fun onPasswordChanged(newPassword: String) {
        analyzeJob?.cancel()
        if (newPassword.isEmpty()) {
            _uiState.update {
                it.copy(
                    passwordInput = newPassword,
                    isAnalyzing = false,
                    errorMessage = null,
                    result = PasswordAnalyzerResult()
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                passwordInput = newPassword,
                isAnalyzing = true,
                errorMessage = null
            )
        }

        analyzeJob = viewModelScope.launch {
            try {
                val analysisResult = repository.analyzePassword(newPassword)
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        result = analysisResult,
                        errorMessage = null
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isAnalyzing = false,
                        errorMessage = e.message ?: "Failed to analyze password"
                    )
                }
            }
        }
    }

    fun toggleVisibility() {
        _uiState.update { it.copy(isPasswordVisible = !it.isPasswordVisible) }
    }

    fun clear() {
        analyzeJob?.cancel()
        _uiState.value = PasswordAnalyzerUiState()
    }
}
