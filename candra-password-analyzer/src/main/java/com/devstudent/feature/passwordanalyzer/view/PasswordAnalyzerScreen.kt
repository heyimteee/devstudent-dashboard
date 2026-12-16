package com.devstudent.feature.passwordanalyzer.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.devstudent.feature.passwordanalyzer.model.PasswordAnalyzerResult
import com.devstudent.feature.passwordanalyzer.model.PasswordStrengthLevel
import com.devstudent.feature.passwordanalyzer.viewmodel.PasswordAnalyzerUiState
import java.util.Locale

// ============================================================================
// VIEW layer (Candra)
// ============================================================================
// Pure UI: draw whatever is inside `uiState`. No API calls, no business logic.
// - Receive data through parameters (uiState).
// - Send user actions UP as lambdas, e.g. `onRefresh: () -> Unit`, and let
//   PasswordAnalyzerMain wire them to ViewModel functions.
// - Split into as many composables/files inside view/ as you like.
// ============================================================================

/** Main screen of the Password Entropy Analyzer feature; renders [uiState]. */
@Composable
fun PasswordAnalyzerScreen(
    uiState: PasswordAnalyzerUiState,
    modifier: Modifier = Modifier,
    onPasswordChanged: (String) -> Unit = {},
    onToggleVisibility: () -> Unit = {},
    onClear: () -> Unit = {},
) {
    val result = uiState.result

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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
            keyboardOptions = noSuggestionsKeyboardOptions(),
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
        } else if (uiState.passwordInput.isEmpty()) {
            Text(
                text = "Type a password to analyze it.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = "Strength Level: ${result.strengthLevel.label}",
                    style = MaterialTheme.typography.titleMedium,
                )

                Text(
                    text = "Entropy: ${String.format(Locale.US, "%.1f", result.entropyBits)} bits",
                    style = MaterialTheme.typography.bodyMedium,
                )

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
private fun PasswordAnalyzerScreenEmptyPreview() {
    MaterialTheme {
        PasswordAnalyzerScreen(uiState = PasswordAnalyzerUiState())
    }
}

@Preview(showBackground = true)
@Composable
private fun PasswordAnalyzerScreenFilledPreview() {
    MaterialTheme {
        PasswordAnalyzerScreen(
            uiState = PasswordAnalyzerUiState(
                passwordInput = "S3cur3!Pass#2026",
                isPasswordVisible = true,
                result = PasswordAnalyzerResult(
                    length = 16,
                    entropyBits = 91.8,
                    strengthLevel = PasswordStrengthLevel.VERY_STRONG,
                    hasLowercase = true,
                    hasUppercase = true,
                    hasDigit = true,
                    hasSymbol = true,
                ),
            )
        )
    }
}

private fun noSuggestionsKeyboardOptions(): KeyboardOptions = KeyboardOptions(
    autoCorrectEnabled = false,
    keyboardType = KeyboardType.Password
)
