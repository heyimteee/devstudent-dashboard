package com.devstudent.feature.exchangerate

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.exchangerate.view.ExchangeRateScreen
import com.devstudent.feature.exchangerate.viewmodel.ExchangeRateViewModel

// ============================================================================
//  Tech Subscriptions Converter - FEATURE ENTRY POINT (Salma)
// ============================================================================
//  !!! DO NOT DELETE, RENAME, OR MOVE THIS FILE / FUNCTION !!!
//
//  `ExchangeRateMain` is the ONLY thing the dashboard (:app) knows about your
//  feature. When the user taps the "Tech Subscriptions Converter" button on the dashboard,
//  the app navigates to a page and calls `ExchangeRateMain(...)` to draw it.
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
//  Only edit files inside `salma-exchange-rate/`. Everything outside this folder
//  is shared and is maintained by the integrator.
// ============================================================================

/**
 * Root composable of the Tech Subscriptions Converter feature, called by the dashboard.
 *
 * @param modifier Layout modifier supplied by the dashboard (already includes
 *   the padding for the top bar). Pass it to your outermost layout.
 */
@Composable
fun ExchangeRateMain(modifier: Modifier = Modifier) {
    val viewModel: ExchangeRateViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ExchangeRateScreen(
        uiState = uiState,
        onRefresh = {
            viewModel.refresh()
        },
        modifier = modifier,
    )
}
