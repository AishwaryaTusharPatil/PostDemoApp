
package com.example.postdemoapp.presentation.login

import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class LoginViewModelTest {

    private lateinit var viewModel: LoginViewModel

    @Before
    fun setup() {
        viewModel = LoginViewModel()
    }

    @Test
    fun `initial state should have empty fields and submit disabled`() {
        val state = viewModel.uiState.value

        assertEquals("", state.email)
        assertEquals("", state.password)
        assertFalse(state.isEmailValid)
        assertFalse(state.isPasswordValid)
        assertFalse(state.isSubmitEnabled)
        assertFalse(state.showEmailError)
        assertFalse(state.showPasswordError)
    }

    @Test
    fun `valid email should update email validation state`() {
        viewModel.onEmailChanged("test@gmail.com")

        val state = viewModel.uiState.value

        assertTrue(state.isEmailValid)
        assertFalse(state.showEmailError)
    }

    @Test
    fun `invalid email should show email error`() {
        viewModel.onEmailChanged("invalid-email")

        val state = viewModel.uiState.value

        assertFalse(state.isEmailValid)
        assertTrue(state.showEmailError)
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `email with leading and trailing spaces should be valid`() {
        viewModel.onEmailChanged("  test@gmail.com  ")

        val state = viewModel.uiState.value

        assertTrue(state.isEmailValid)
        assertEquals("  test@gmail.com  ", state.email)
    }

    @Test
    fun `password with exactly 8 characters should be valid`() {
        viewModel.onPasswordChanged("password")

        val state = viewModel.uiState.value

        assertTrue(state.isPasswordValid)
        assertFalse(state.showPasswordError)
    }

    @Test
    fun `password with exactly 15 characters should be valid`() {
        viewModel.onPasswordChanged("123456789012345")

        val state = viewModel.uiState.value

        assertTrue(state.isPasswordValid)
        assertFalse(state.showPasswordError)
    }

    @Test
    fun `password with less than 8 characters should be invalid`() {
        viewModel.onPasswordChanged("pass123")

        val state = viewModel.uiState.value

        assertFalse(state.isPasswordValid)
        assertTrue(state.showPasswordError)
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `password with more than 15 characters should be invalid`() {
        viewModel.onPasswordChanged("1234567890123456")

        val state = viewModel.uiState.value

        assertFalse(state.isPasswordValid)
        assertTrue(state.showPasswordError)
    }

    @Test
    fun `valid email and password should enable submit`() {
        viewModel.onEmailChanged("test@gmail.com")
        viewModel.onPasswordChanged("password123")

        val state = viewModel.uiState.value

        assertTrue(state.isEmailValid)
        assertTrue(state.isPasswordValid)
        assertTrue(state.isSubmitEnabled)
    }

    @Test
    fun `invalid email and valid password should keep submit disabled`() {
        viewModel.onEmailChanged("invalid-email")
        viewModel.onPasswordChanged("password123")

        val state = viewModel.uiState.value

        assertFalse(state.isEmailValid)
        assertTrue(state.isPasswordValid)
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `valid email and invalid password should keep submit disabled`() {
        viewModel.onEmailChanged("test@gmail.com")
        viewModel.onPasswordChanged("short")

        val state = viewModel.uiState.value

        assertTrue(state.isEmailValid)
        assertFalse(state.isPasswordValid)
        assertFalse(state.isSubmitEnabled)
    }

    @Test
    fun `empty email should not show email error`() {
        viewModel.onEmailChanged("")

        val state = viewModel.uiState.value

        assertFalse(state.isEmailValid)
        assertFalse(state.showEmailError)
    }

    @Test
    fun `empty password should not show password error`() {
        viewModel.onPasswordChanged("")

        val state = viewModel.uiState.value

        assertFalse(state.isPasswordValid)
        assertFalse(state.showPasswordError)
    }

    @Test
    fun `updating email should retain existing password`() {
        viewModel.onPasswordChanged("password123")

        viewModel.onEmailChanged("test@gmail.com")

        val state = viewModel.uiState.value

        assertEquals("test@gmail.com", state.email)
        assertEquals("password123", state.password)
        assertTrue(state.isSubmitEnabled)
    }

    @Test
    fun `updating password should retain existing email`() {
        viewModel.onEmailChanged("test@gmail.com")

        viewModel.onPasswordChanged("password123")

        val state = viewModel.uiState.value

        assertEquals("test@gmail.com", state.email)
        assertEquals("password123", state.password)
        assertTrue(state.isSubmitEnabled)
    }
}
