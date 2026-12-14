package com.devstudent.feature.passwordanalyzer.viewmodel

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
        viewModel = PasswordAnalyzerViewModel()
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
        assertEquals(PasswordStrengthLevel.NONE, state.result.strengthLevel)
    }

    @Test
    fun `empty password triggers warning notification and skips analysis`() = runTest {
        viewModel.onPasswordChanged("Abcdefghijk")
        advanceUntilIdle()

        viewModel.onPasswordChanged("")

        val state = viewModel.uiState.value
        assertEquals("", state.passwordInput)
        assertFalse(state.isAnalyzing)
        assertEquals("Warning: Password field is empty.", state.errorMessage)
        assertEquals(PasswordStrengthLevel.NONE, state.result.strengthLevel)
    }

    @Test
    fun `valid password updates result and clears errorMessage`() = runTest {
        viewModel.onPasswordChanged("")
        viewModel.onPasswordChanged("Abcdefghijklmnop1!")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals("Abcdefghijklmnop1!", state.passwordInput)
        assertFalse(state.isAnalyzing)
        assertNull(state.errorMessage)
        assertEquals(PasswordStrengthLevel.VERY_STRONG, state.result.strengthLevel)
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
        viewModel.onPasswordChanged("Abcdefghijk")
        viewModel.toggleVisibility()
        advanceUntilIdle()

        viewModel.clear()

        val state = viewModel.uiState.value
        assertEquals("", state.passwordInput)
        assertFalse(state.isPasswordVisible)
        assertNull(state.errorMessage)
        assertEquals(PasswordStrengthLevel.NONE, state.result.strengthLevel)
    }
}
