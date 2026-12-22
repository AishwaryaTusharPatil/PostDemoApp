package com.example.postdemoapp.presentation.navigation

import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.postdemoapp.presentation.login.LoginScreen
import com.example.postdemoapp.presentation.posts.HomeScreen
import com.example.postdemoapp.presentation.posts.SessionViewModel
import kotlinx.coroutines.launch

@Composable
fun Navigation() {

    val navController = rememberNavController()

    val sessionViewModel: SessionViewModel = hiltViewModel()

    val isLoggedIn by sessionViewModel.isLoggedIn
        .collectAsStateWithLifecycle()

    val coroutineScope = rememberCoroutineScope()

    if (isLoggedIn == null) {

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
        }

    } else {

        val startDestination = if (isLoggedIn == true) {
            AppDestinations.HOME
        } else {
            AppDestinations.LOGIN
        }

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {

            composable(AppDestinations.LOGIN) {

                LoginScreen(
                    onLoginSuccess = { email ->

                        coroutineScope.launch {

                            sessionViewModel.login(email)

                            navController.navigate(
                                AppDestinations.HOME
                            ) {
                                popUpTo(AppDestinations.LOGIN) {
                                    inclusive = true
                                }
                            }
                        }
                    }
                )
            }

            composable(AppDestinations.HOME) {

                HomeScreen(
                    onLogout = {

                        coroutineScope.launch {

                            sessionViewModel.logout()

                            navController.navigate(
                                AppDestinations.LOGIN
                            ) {
                                popUpTo(AppDestinations.HOME) {
                                    inclusive = true
                                }
                            }
                        }
                    }
                )
            }
        }
    }
}