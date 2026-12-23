package com.example.postdemoapp.presentation.login

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun LoginScreen(
    onLoginSuccess: (String) -> Unit,
    loginViewModel: LoginViewModel = viewModel()
) {
    val uiState by loginViewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        LoginHeader()

        Spacer(modifier = Modifier.height(32.dp))

        EmailTextField(
            email = uiState.email,
            onEmailChange = loginViewModel::onEmailChanged,
            isError = uiState.showEmailError
        )

        Spacer(modifier = Modifier.height(16.dp))

        PasswordTextField(
            password = uiState.password,
            onPasswordChange = loginViewModel::onPasswordChanged,
            isError = uiState.showPasswordError
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = {
                loginViewModel.onLoginClicked()
                onLoginSuccess(uiState.email.trim())
            },
            enabled = uiState.isSubmitEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Submit")
        }
    }
}