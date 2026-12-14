package com.devstudent.feature.passwordanalyzer

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.passwordanalyzer.view.PasswordAnalyzerScreen
import com.devstudent.feature.passwordanalyzer.viewmodel.PasswordAnalyzerViewModel

// ============================================================================
//  Password Entropy Analyzer - FEATURE ENTRY POINT (Candra)
// ============================================================================
//  !!! DO NOT DELETE, RENAME, OR MOVE THIS FILE / FUNCTION !!!
//
//  `PasswordAnalyzerMain` is the ONLY thing the dashboard (:app) knows about your
//  feature. When the user taps the "Password Entropy Analyzer" button on the dashboard,
//  the app navigates to a page and calls `PasswordAnalyzerMain(...)` to draw it.
//  It is already linked in app/.../FeatureRegistry.kt - you don't touch that.
//
//  Think of this as YOUR feature's "main": the root UI of your mini-app.
//  - Keep the function name and its parameter list exactly as they are.
//  - The dashboard already provides the top bar (title + back button), so
//    just fill the remaining space with your UI.
//  - Put the real UI in view/, state & logic in viewmodel/, data in model/.
//    This function should stay a thin bridge: get the ViewModel, observe the
//    state, hand it to the screen.
//
//  Only edit files inside `candra-password-analyzer/`. Everything outside this folder
//  is shared and is maintained by the integrator.
// ============================================================================

/**
 * Root composable of the Password Entropy Analyzer feature, called by the dashboard.
 *
 * @param modifier Layout modifier supplied by the dashboard (already includes
 *   the padding for the top bar). Pass it to your outermost layout.
 */
@Composable
fun PasswordAnalyzerMain(
    modifier: Modifier = Modifier
) {
    val viewModel: PasswordAnalyzerViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(modifier = modifier.fillMaxSize()) {
        PasswordAnalyzerScreen(
            uiState = uiState,
            onPasswordChanged = viewModel::onPasswordChanged,
            onToggleVisibility = viewModel::toggleVisibility,
            onClear = viewModel::clear,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun PasswordAnalyzerMainPreview() {
    MaterialTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            PasswordAnalyzerMain()
        }
    }
}
