package com.example.postdemoapp.presentation.login

import android.util.Patterns
import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class LoginViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())

    val uiState = _uiState.asStateFlow()

    fun onEmailChanged(email: String) {
        updateLoginState(email = email)
    }

    fun onPasswordChanged(password: String) {
        updateLoginState(password = password)
    }

    private fun updateLoginState(
        email: String = _uiState.value.email,
        password: String = _uiState.value.password
    ) {
        val isEmailValid = Patterns.EMAIL_ADDRESS
            .matcher(email.trim())
            .matches()

        val isPasswordValid = password.length in 8..15

        _uiState.update { currentState ->
            currentState.copy(
                email = email,
                password = password,
                isEmailValid = isEmailValid,
                isPasswordValid = isPasswordValid,
                isSubmitEnabled = isEmailValid && isPasswordValid,
                showEmailError = email.isNotEmpty() && !isEmailValid,
                showPasswordError = password.isNotEmpty() && !isPasswordValid
            )
        }
    }

    fun onLoginClicked() {
        // Authentication will be implemented later.
    }
}