package com.devstudent.feature.technews

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.technews.view.TechNewsScreen
import com.devstudent.feature.technews.viewmodel.TechNewsViewModel

// Feature entry point (dipanggil oleh dashboard). JANGAN dihapus / di-rename.
// Tugasnya hanya jembatan: ambil ViewModel, amati state, teruskan ke Screen.

/**
 * Root composable of the Tech News Keyword Filter feature, called by the dashboard.
 *
 * @param modifier Layout modifier supplied by the dashboard.
 */
@Composable
fun TechNewsMain(modifier: Modifier = Modifier) {
    val viewModel: TechNewsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    TechNewsScreen(
        uiState = uiState,
        onRefresh = viewModel::load,
        onToggleKeyword = viewModel::toggleKeyword,
        modifier = modifier,
    )
}