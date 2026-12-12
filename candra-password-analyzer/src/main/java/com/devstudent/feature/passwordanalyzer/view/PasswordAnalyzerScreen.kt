package com.devstudent.feature.passwordanalyzer.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devstudent.feature.passwordanalyzer.viewmodel.PasswordAnalyzerUiState

// ============================================================================
//  VIEW layer (Candra)
// ============================================================================
//  Pure UI: draw whatever is inside `uiState`. No API calls, no business logic.
//  - Receive data through parameters (uiState).
//  - Send user actions UP as lambdas, e.g. `onRefresh: () -> Unit`, and let
//    PasswordAnalyzerMain wire them to ViewModel functions.
//  - Split into as many composables/files inside view/ as you like.
//
//  Everything below is a placeholder - replace it with your real UI.
// ============================================================================

/** Main screen of the Password Entropy Analyzer feature; renders [uiState]. */
@Composable
fun PasswordAnalyzerScreen(
    uiState: PasswordAnalyzerUiState,
    onPasswordChanged: (String) -> Unit = {},
    onToggleVisibility: () -> Unit = {},
    onClear: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val result = uiState.result

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = "Password Entropy Analyzer",
            style = MaterialTheme.typography.headlineSmall,
        )

        OutlinedTextField(
            value = uiState.passwordInput,
            onValueChange = onPasswordChanged,
            label = { Text("Enter candidate password (in-memory)") },
            singleLine = true,
            visualTransformation = if (uiState.isPasswordVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            trailingIcon = {
                TextButton(onClick = onToggleVisibility) {
                    Text(if (uiState.isPasswordVisible) "Hide" else "Show")
                }
            },
            modifier = Modifier.fillMaxWidth(),
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = if (uiState.isAnalyzing) {
                    "Analyzing (${result.length} chars)..."
                } else {
                    "Length: ${result.length} characters"
                },
                style = MaterialTheme.typography.bodyMedium,
            )

            OutlinedButton(
                onClick = onClear,
                enabled = uiState.passwordInput.isNotEmpty(),
            ) {
                Text("Clear")
            }
        }

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Security Score: ${result.score}/100 (${result.strengthLevel.label})",
                    style = MaterialTheme.typography.titleMedium,
                )
                LinearProgressIndicator(
                    progress = { (result.score / 100f).coerceIn(0f, 1f) },
                    modifier = Modifier.fillMaxWidth(),
                )
                Text(text = "Entropy: ${result.analysisBits} bits")
                Text(text = "Estimated Crack Time: ${result.estimatedCrackTime}")
                Text(
                    text = "Character Sets: " +
                        "a-z [${if (result.hasLowercase) "✓" else "✗"}]  " +
                        "A-Z [${if (result.hasUppercase) "✓" else "✗"}]  " +
                        "0-9 [${if (result.hasDigit) "✓" else "✗"}]  " +
                        "Symbols [${if (result.hasSymbol) "✓" else "✗"}]",
                    style = MaterialTheme.typography.bodySmall,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun PasswordAnalyzerScreenPreview() {
    MaterialTheme {
        PasswordAnalyzerScreen(uiState = PasswordAnalyzerUiState())
    }
}