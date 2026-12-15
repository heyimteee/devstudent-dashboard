package com.devstudent.feature.passwordanalyzer.model

import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.log2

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

/** Strength tiers derived from estimated password entropy in bits. */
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
    val entropyBits: Double = 0.0,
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

            val hasLower = password.any { it.isLowerCase() }
            val hasUpper = password.any { it.isUpperCase() }
            val hasDigit = password.any { it.isDigit() }
            val hasSymbol = password.any { !it.isLetterOrDigit() }

            var poolSize = 0
            if (hasLower) poolSize += 26
            if (hasUpper) poolSize += 26
            if (hasDigit) poolSize += 10
            if (hasSymbol) poolSize += 32

            val effectiveLength = password.toSet().size
            val entropyBits = if (poolSize > 0) {
                effectiveLength * log2(poolSize.toDouble())
            } else {
                0.0
            }

            val isCommon = password.lowercase() in COMMON_PASSWORDS
            val strengthLevel = when {
                isCommon -> PasswordStrengthLevel.VERY_WEAK
                entropyBits < 28.0 -> PasswordStrengthLevel.VERY_WEAK
                entropyBits < 36.0 -> PasswordStrengthLevel.WEAK
                entropyBits < 60.0 -> PasswordStrengthLevel.MODERATE
                entropyBits < 80.0 -> PasswordStrengthLevel.STRONG
                else -> PasswordStrengthLevel.VERY_STRONG
            }

            return PasswordAnalyzerResult(
                length = password.length,
                entropyBits = entropyBits,
                strengthLevel = strengthLevel,
                hasLowercase = hasLower,
                hasUppercase = hasUpper,
                hasDigit = hasDigit,
                hasSymbol = hasSymbol
            )
        }

        private companion object {
            val COMMON_PASSWORDS = setOf(
                "password",
                "password123",
                "123456",
                "12345678",
                "123456789",
                "qwerty",
                "abc123",
                "letmein",
                "admin",
                "welcome",
                "iloveyou",
                "monkey"
            )
        }
    }
}

/** Single source of data for the Password Entropy Analyzer feature. */
class PasswordAnalyzerRepository(
    private val dispatcher: CoroutineDispatcher = Dispatchers.Default
) {
    suspend fun analyzePassword(password: String): PasswordAnalyzerResult =
        withContext(dispatcher) {
            PasswordAnalyzerIntent.AnalyzePassword(password).calculateStrength()
        }
}
