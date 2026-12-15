package com.devstudent.feature.passwordanalyzer.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordAnalyzerIntentTest {

    @Test
    fun `empty password returns default NONE result with zero entropy`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("").calculateStrength()

        assertEquals(0, result.length)
        assertEquals(0.0, result.entropyBits, 0.01)
        assertEquals(PasswordStrengthLevel.NONE, result.strengthLevel)
        assertFalse(result.hasLowercase)
        assertFalse(result.hasUppercase)
        assertFalse(result.hasDigit)
        assertFalse(result.hasSymbol)
    }

    @Test
    fun `repeated characters like aaaaaaaaaaaa are penalized and not MODERATE or STRONG`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("aaaaaaaaaaaa").calculateStrength()

        assertEquals(12, result.length)
        assertEquals(PasswordStrengthLevel.VERY_WEAK, result.strengthLevel)
        assertNotEquals(PasswordStrengthLevel.MODERATE, result.strengthLevel)
        assertNotEquals(PasswordStrengthLevel.STRONG, result.strengthLevel)
        assertTrue(result.entropyBits < 28.0)
    }

    @Test
    fun `common password Password123 is capped and not MODERATE or STRONG`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Password123").calculateStrength()

        assertEquals(11, result.length)
        assertEquals(PasswordStrengthLevel.VERY_WEAK, result.strengthLevel)
        assertNotEquals(PasswordStrengthLevel.MODERATE, result.strengthLevel)
        assertNotEquals(PasswordStrengthLevel.STRONG, result.strengthLevel)
    }

    @Test
    fun `common passwords like password and 12345678 are rated VERY_WEAK`() {
        val passwordResult = PasswordAnalyzerIntent.AnalyzePassword("password").calculateStrength()
        val digitsResult = PasswordAnalyzerIntent.AnalyzePassword("12345678").calculateStrength()

        assertEquals(PasswordStrengthLevel.VERY_WEAK, passwordResult.strengthLevel)
        assertEquals(PasswordStrengthLevel.VERY_WEAK, digitsResult.strengthLevel)
    }

    @Test
    fun `password with 28 to 36 bits of entropy returns WEAK`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("abcdefg").calculateStrength()

        assertEquals(7, result.length)
        assertEquals(PasswordStrengthLevel.WEAK, result.strengthLevel)
        assertTrue(result.entropyBits in 28.0..36.0)
    }

    @Test
    fun `password with 36 to 60 bits of entropy returns MODERATE`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("abcdefghij").calculateStrength()

        assertEquals(10, result.length)
        assertEquals(PasswordStrengthLevel.MODERATE, result.strengthLevel)
        assertTrue(result.hasLowercase)
        assertTrue(result.entropyBits in 36.0..60.0)
    }

    @Test
    fun `password with 60 to 80 bits of entropy returns STRONG`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Abcdefghijkl").calculateStrength()

        assertEquals(12, result.length)
        assertEquals(PasswordStrengthLevel.STRONG, result.strengthLevel)
        assertTrue(result.hasLowercase)
        assertTrue(result.hasUppercase)
        assertTrue(result.entropyBits in 60.0..80.0)
    }

    @Test
    fun `password with 80 or more bits of entropy returns VERY_STRONG`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Abcdefghijklmnop1!").calculateStrength()

        assertEquals(18, result.length)
        assertEquals(PasswordStrengthLevel.VERY_STRONG, result.strengthLevel)
        assertTrue(result.hasLowercase)
        assertTrue(result.hasUppercase)
        assertTrue(result.hasDigit)
        assertTrue(result.hasSymbol)
        assertTrue(result.entropyBits >= 80.0)
    }
}
