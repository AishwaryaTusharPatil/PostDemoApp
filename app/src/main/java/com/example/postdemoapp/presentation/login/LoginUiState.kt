package com.example.postdemoapp.presentation.login

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val isEmailValid: Boolean = false,
    val isPasswordValid: Boolean = false,
    val isSubmitEnabled: Boolean = false,
    val showEmailError: Boolean = false,
    val showPasswordError: Boolean = false
)