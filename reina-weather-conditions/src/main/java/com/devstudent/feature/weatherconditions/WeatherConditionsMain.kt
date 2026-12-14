package com.devstudent.feature.weatherconditions

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.devstudent.feature.weatherconditions.view.WeatherConditionsScreen
import com.devstudent.feature.weatherconditions.viewmodel.WeatherConditionsViewModel

// ============================================================================
//  Commute & Rain Advisor - FEATURE ENTRY POINT (Reina)
// ============================================================================
//  !!! DO NOT DELETE, RENAME, OR MOVE THIS FILE / FUNCTION !!!
//
//  `WeatherConditionsMain` is the ONLY thing the dashboard (:app) knows about your
//  feature. When the user taps the "Commute & Rain Advisor" button on the dashboard,
//  the app navigates to a page and calls `WeatherConditionsMain(...)` to draw it.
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
//  Only edit files inside `reina-weather-conditions/`. Everything outside this folder
//  is shared and is maintained by the integrator.
// ============================================================================

/**
 * Root composable of the Commute & Rain Advisor feature, called by the dashboard.
 *
 * @param modifier Layout modifier supplied by the dashboard (already includes
 *   the padding for the top bar). Pass it to your outermost layout.
 */
@Composable
fun WeatherConditionsMain(modifier: Modifier = Modifier) {
    val viewModel: WeatherConditionsViewModel = viewModel()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    WeatherConditionsScreen(
        uiState = uiState,
        modifier = modifier,
        onCityChange = viewModel::onCityChange,
        onCheck = viewModel::check,
    )
}