package com.devstudent.feature.passwordanalyzer.model

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasswordAnalyzerIntentTest {

    @Test
    fun `empty password returns default NONE result`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("").calculateStrength()

        assertEquals(0, result.length)
        assertEquals(PasswordStrengthLevel.NONE, result.strengthLevel)
        assertFalse(result.hasLowercase)
        assertFalse(result.hasUppercase)
        assertFalse(result.hasDigit)
        assertFalse(result.hasSymbol)
    }

    @Test
    fun `password with 1 to 7 characters returns WEAK`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Ab1!xyz").calculateStrength()

        assertEquals(7, result.length)
        assertEquals(PasswordStrengthLevel.WEAK, result.strengthLevel)
    }

    @Test
    fun `password with 8 to 10 characters and at least one character type returns MODERATE`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("abcdefgh").calculateStrength()

        assertEquals(8, result.length)
        assertEquals(PasswordStrengthLevel.MODERATE, result.strengthLevel)
        assertTrue(result.hasLowercase)
    }

    @Test
    fun `password with 11 to 16 characters and both cases returns STRONG`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Abcdefghijk").calculateStrength()

        assertEquals(11, result.length)
        assertEquals(PasswordStrengthLevel.STRONG, result.strengthLevel)
        assertTrue(result.hasLowercase)
        assertTrue(result.hasUppercase)
    }

    @Test
    fun `password with 11 to 16 characters without both cases falls back to MODERATE`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("abcdefghijk").calculateStrength()

        assertEquals(11, result.length)
        assertEquals(PasswordStrengthLevel.MODERATE, result.strengthLevel)
    }

    @Test
    fun `password over 16 characters with all four character types returns VERY_STRONG`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Abcdefghijklmnop1!").calculateStrength()

        assertEquals(18, result.length)
        assertEquals(PasswordStrengthLevel.VERY_STRONG, result.strengthLevel)
        assertTrue(result.hasLowercase)
        assertTrue(result.hasUppercase)
        assertTrue(result.hasDigit)
        assertTrue(result.hasSymbol)
    }

    @Test
    fun `password over 16 characters missing digit or symbol returns STRONG if both cases present`() {
        val result = PasswordAnalyzerIntent.AnalyzePassword("Abcdefghijklmnopq").calculateStrength()

        assertEquals(17, result.length)
        assertEquals(PasswordStrengthLevel.STRONG, result.strengthLevel)
    }
}
