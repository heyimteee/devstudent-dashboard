package com.devstudent.feature.passwordanalyzer.model

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.roundToInt

// ============================================================================
//  MODEL / DATA layer (Candra)
// ============================================================================
//  Data source for this feature: Local, in-memory processing (the password is NEVER saved)
//
//  Everything about getting and shaping data lives in model/:
//  - data classes / DTOs for the JSON or DB rows
//  - Retrofit API interface, Room entity/DAO/database, etc.
//  - this repository: the single entry point the ViewModel talks to. It fetches
//    raw data, converts it to clean models, and does it off the main thread
//    (`withContext(Dispatchers.IO) { ... }`).
//
//  Organise sub-packages however you like (e.g. model/remote, model/local).
//  API keys must NOT be hardcoded/committed - see the README.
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
    val analysisBits: Double = 0.0,
    val score: Int = 0,
    val strengthLevel: PasswordStrengthLevel = PasswordStrengthLevel.NONE,
    val estimatedCrackTime: String = "-",
    val hasLowercase: Boolean = false,
    val hasUppercase: Boolean = false,
    val hasDigit: Boolean = false,
    val hasSymbol: Boolean = false
)

sealed interface PasswordAnalyzerIntent {
    data class PasswordChanged(val value: String) : PasswordAnalyzerIntent
    data object ToggleVisibility : PasswordAnalyzerIntent
    data object Clear : PasswordAnalyzerIntent
}

class PasswordAnalyzerRepository {
    private val guessesPerSecond: Double = 10_000_000_000.0

    suspend fun analyzePassword(password: String): PasswordAnalyzerResult =
        withContext(Dispatchers.Default) {
            if (password.isEmpty()) {
                return@withContext PasswordAnalyzerResult()
            }

            val hasLower = password.any { it.isLowerCase() }
            val hasUpper = password.any { it.isUpperCase() }
            val hasDigit = password.any { it.isDigit() }
            val hasSymbol = password.any { !it.isLetterOrDigit() }

            var charsetPool = 0
            if (hasLower) charsetPool += 26
            if (hasUpper) charsetPool += 26
            if (hasDigit) charsetPool += 10
            if (hasSymbol) charsetPool += 32
            val effectivePool = charsetPool.coerceAtLeast(1)

            val rawEntropy = password.length * (ln(effectivePool.toDouble()) / ln(2.0))
            val roundedEntropy = (rawEntropy * 100.0).roundToInt() / 100.0

            val score = ((rawEntropy / 100.0) * 100.0)
                .roundToInt()
                .coerceIn(1, 100)

            val level = when (score) {
                in 1..24 -> PasswordStrengthLevel.VERY_WEAK
                in 25..44 -> PasswordStrengthLevel.WEAK
                in 45..64 -> PasswordStrengthLevel.MODERATE
                in 65..84 -> PasswordStrengthLevel.STRONG
                else -> PasswordStrengthLevel.VERY_STRONG
            }

            val averageGuesses = 0.5 * 2.0.pow(rawEntropy.coerceAtMost(256.0))
            val secondsToCrack = averageGuesses / guessesPerSecond

            PasswordAnalyzerResult(
                length = password.length,
                analysisBits = roundedEntropy,
                score = score,
                strengthLevel = level,
                estimatedCrackTime = formatDuration(secondsToCrack),
                hasLowercase = hasLower,
                hasUppercase = hasUpper,
                hasDigit = hasDigit,
                hasSymbol = hasSymbol
            )
        }

    private fun formatDuration(seconds: Double): String {
        val minute = 60.0
        val hour = 3_600.0
        val day = 86_400.0
        val year = 31_536_000.0

        return when {
            seconds < 1.0 -> "< 1 second"
            seconds < minute -> "${seconds.roundToInt()} second"
            seconds < hour -> "${(seconds / minute).roundToInt()} minutes"
            seconds < day -> "${(seconds / hour).roundToInt()} hours"
            seconds < year -> "${(seconds / day).roundToInt()} days"
            seconds < year * 1_000 -> "${(seconds / year).roundToInt()} years"
            seconds < year * 1_000_000 -> "${(seconds / (year * 1_000)).roundToInt()} thousand years"
            seconds < year * 1_000_000_000 -> "${(seconds / (year * 1_000_000)).roundToInt()} million years"
            else -> "Millions years"
        }
    }
}