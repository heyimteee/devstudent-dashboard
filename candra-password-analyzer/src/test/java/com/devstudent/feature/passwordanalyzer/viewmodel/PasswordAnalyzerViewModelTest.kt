package com.devstudent.feature.passwordanalyzer.viewmodel

import com.devstudent.feature.passwordanalyzer.model.PasswordAnalyzerRepository
import com.devstudent.feature.passwordanalyzer.model.PasswordStrengthLevel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PasswordAnalyzerViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var viewModel: PasswordAnalyzerViewModel

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        viewModel = PasswordAnalyzerViewModel(
            repository = PasswordAnalyzerRepository(testDispatcher)
        )
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun `initial state is empty with no error`() {
        val state = viewModel.uiState.value

        assertEquals("", state.passwordInput)
        assertFalse(state.isPasswordVisible)
        assertFalse(state.isAnalyzing)
        assertNull(state.errorMessage)
        assertEquals(0.0, state.result.entropyBits, 0.01)
        assertEquals(PasswordStrengthLevel.NONE, state.result.strengthLevel)
    }

    @Test
    fun `empty password resets result and clears errorMessage`() = runTest {
        viewModel.onPasswordChanged("Abcdefghijkl")
        advanceUntilIdle()

        viewModel.onPasswordChanged("")

        val state = viewModel.uiState.value
        assertEquals("", state.passwordInput)
        assertFalse(state.isAnalyzing)
        assertNull(state.errorMessage)
        assertEquals(0.0, state.result.entropyBits, 0.01)
        assertEquals(PasswordStrengthLevel.NONE, state.result.strengthLevel)
    }

    @Test
    fun `rapid password changes cancel previous job without setting cancellation error`() = runTest {
        viewModel.onPasswordChanged("Abcdefghijkl")
        viewModel.onPasswordChanged("S3cur3!Pass#2026")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("S3cur3!Pass#2026", state.passwordInput)
        assertFalse(state.isAnalyzing)
        assertNull(state.errorMessage)
        assertEquals(PasswordStrengthLevel.VERY_STRONG, state.result.strengthLevel)
        assertTrue(state.result.entropyBits >= 80.0)
    }

    @Test
    fun `valid password updates result and entropyBits`() = runTest {
        viewModel.onPasswordChanged("Abcdefghijklmnop1!")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Abcdefghijklmnop1!", state.passwordInput)
        assertFalse(state.isAnalyzing)
        assertNull(state.errorMessage)
        assertEquals(PasswordStrengthLevel.VERY_STRONG, state.result.strengthLevel)
        assertTrue(state.result.entropyBits >= 80.0)
    }

    @Test
    fun `toggleVisibility flips isPasswordVisible`() {
        assertFalse(viewModel.uiState.value.isPasswordVisible)

        viewModel.toggleVisibility()
        assertTrue(viewModel.uiState.value.isPasswordVisible)

        viewModel.toggleVisibility()
        assertFalse(viewModel.uiState.value.isPasswordVisible)
    }

    @Test
    fun `clear resets uiState to default`() = runTest {
        viewModel.onPasswordChanged("Abcdefghijkl")
        viewModel.toggleVisibility()
        advanceUntilIdle()

        viewModel.clear()

        val state = viewModel.uiState.value
        assertEquals("", state.passwordInput)
        assertFalse(state.isPasswordVisible)
        assertNull(state.errorMessage)
        assertEquals(0.0, state.result.entropyBits, 0.01)
        assertEquals(PasswordStrengthLevel.NONE, state.result.strengthLevel)
    }
}
