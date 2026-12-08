package com.devstudent.feature.exchangerate.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devstudent.feature.exchangerate.viewmodel.ExchangeRateUiState

// ============================================================================
//  VIEW layer (Salma)
// ============================================================================
//  Pure UI: draw whatever is inside `uiState`. No API calls, no business logic.
//  - Receive data through parameters (uiState).
//  - Send user actions UP as lambdas, e.g. `onRefresh: () -> Unit`, and let
//    ExchangeRateMain wire them to ViewModel functions.
//  - Split into as many composables/files inside view/ as you like.
//
//  Everything below is a placeholder - replace it with your real UI.
// ============================================================================

/** Main screen of the Tech Subscriptions Converter feature; renders [uiState]. */
@Composable
fun ExchangeRateScreen(
    uiState: ExchangeRateUiState,
    modifier: Modifier = Modifier,
) {
    // TODO(Salma): replace this placeholder with the real UI.
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(text = "Tech Subscriptions Converter", style = MaterialTheme.typography.headlineSmall)
        Text(
            text = "Owned by Salma - under construction",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ExchangeRateScreenPreview() {
    MaterialTheme {
        ExchangeRateScreen(uiState = ExchangeRateUiState())
    }
}
