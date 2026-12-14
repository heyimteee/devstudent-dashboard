package com.devstudent.feature.passwordanalyzer.model

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

// ============================================================================
// MODEL / DATA layer (Candra)
// ============================================================================
// Data source for this feature: Local, in-memory processing (the password is NEVER saved)
//
// Everything about getting and shaping data lives in model/:
// - data classes / DTOs for the JSON or DB rows
// - Retrofit API interface, Room entity/DAO/database, etc.
// - this repository: the single entry point the ViewModel talks to. It fetches
//   raw data, converts it to clean models, and does it off the main thread
//   (`withContext(Dispatchers.IO) { ... }`).
//
// Organise sub-packages however you like (e.g. model/remote, model/local).
// API keys must NOT be hardcoded/committed - see the README.
// ============================================================================

/** Single source of data for the Password Entropy Analyzer feature. */
enum class PasswordStrengthLevel(val label: String) {
    NONE("UNTESTED"),
    VERY_WEAK("VERY WEAK"),
    WEAK("WEAK"),
    MODERATE("MODERATE"),
    STRONG("STRONG"),
    VERY_STRONG("VERY STRONG")
}

data class PasswordAnalyzerResult(
    val length: Int = 0,
    val strengthLevel: PasswordStrengthLevel = PasswordStrengthLevel.NONE,
    val hasLowercase: Boolean = false,
    val hasUppercase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSymbol: Boolean = false
)

sealed interface PasswordAnalyzerIntent {
    data class AnalyzePassword(val password: String) : PasswordAnalyzerIntent {
        fun calculateStrength(): PasswordAnalyzerResult {
            if (password.isEmpty()) {
                return PasswordAnalyzerResult()
            }

            val hasLower = password.hasLowerCase()
            val hasUpper = password.hasUpperCase()
            val hasDigit = password.hasDigit()
            val hasSymbol = password.hasSpecialChar()

            val strengthLevel = when {
                password.length in 0..7 -> PasswordStrengthLevel.WEAK
                password.length in 8..10 -> {
                    if (hasLower || hasUpper || hasDigit || hasSymbol) {
                        PasswordStrengthLevel.MODERATE
                    } else {
                        PasswordStrengthLevel.WEAK
                    }
                }
                password.length in 11..16 -> {
                    if (hasLower && hasUpper) {
                        PasswordStrengthLevel.STRONG
                    } else {
                        PasswordStrengthLevel.MODERATE
                    }
                }
                else -> { // length > 16
                    when {
                        hasLower && hasUpper && hasDigit && hasSymbol -> PasswordStrengthLevel.VERY_STRONG
                        hasLower && hasUpper -> PasswordStrengthLevel.STRONG
                        else -> PasswordStrengthLevel.MODERATE
                    }
                }
            }

            return PasswordAnalyzerResult(
                length = password.length,
                strengthLevel = strengthLevel,
                hasLowercase = hasLower,
                hasUppercase = hasUpper,
                hasDigit = hasDigit,
                hasSymbol = hasSymbol
            )
        }

        private fun CharSequence.hasLowerCase(): Boolean =
            Regex("[a-z]").containsMatchIn(this)

        private fun CharSequence.hasUpperCase(): Boolean =
            Regex("[A-Z]").containsMatchIn(this)

        private fun CharSequence.hasDigit(): Boolean =
            Regex("[0-9]").containsMatchIn(this)

        private fun CharSequence.hasSpecialChar(): Boolean =
            Regex("[^a-zA-Z0-9]").containsMatchIn(this)
    }
}

class PasswordAnalyzerRepository {
    suspend fun analyzePassword(password: String): PasswordAnalyzerResult =
        withContext(Dispatchers.Default) {
            PasswordAnalyzerIntent.AnalyzePassword(password).calculateStrength()
        }
}
