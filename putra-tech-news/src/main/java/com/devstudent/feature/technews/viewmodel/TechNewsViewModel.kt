package com.devstudent.feature.technews.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// ============================================================================
//  VIEWMODEL layer (Putra)
// ============================================================================
//  - Holds the UI state (`uiState`) and survives configuration changes.
//  - Receives user intents as functions (e.g. `fun refresh()`), asks the
//    model/ layer for data, applies the feature logic, and emits new state.
//  - Launch work with `viewModelScope.launch { ... }`. Heavy work / I/O
//    belongs on `Dispatchers.IO` / `Dispatchers.Default` (ideally switched
//    inside the repository with `withContext`).
//
//  Need a Context (e.g. for Room)? Change the parent to
//  `AndroidViewModel(application)` - `viewModel()` in TechNewsMain still works.
// ============================================================================

/** Holds state and business logic for the Tech News Keyword Filter feature. */
class TechNewsViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(TechNewsUiState())

    /** Read-only state observed by the screen. */
    val uiState: StateFlow<TechNewsUiState> = _uiState.asStateFlow()

    // TODO(Putra): create your repository and add intent functions, e.g.
    // private val repository = TechNewsRepository()
    //
    // fun load() {
    //     viewModelScope.launch {
    //         _uiState.update { it.copy(isLoading = true) }
    //         ...
    //     }
    // }
}
