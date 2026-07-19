package com.shieldteq.where

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.shieldteq.where.ui.MainScreen
import com.shieldteq.where.ui.navigation.Screen
import com.shieldteq.where.ui.screens.auth.AuthViewModel
import com.shieldteq.where.ui.screens.auth.LoginScreen
import com.shieldteq.where.ui.screens.settings.UrlSetupScreen
import com.shieldteq.where.ui.theme.WhereTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WhereTheme {
                WhereApp()
            }
        }
    }
}

@Composable
fun WhereApp(
    authViewModel: AuthViewModel = hiltViewModel()
) {
    val isAuthorized by authViewModel.isAuthorized.collectAsState()
    val navController = rememberNavController()

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        authViewModel.handleLoginResult(result.data)
    }

    LaunchedEffect(launcher) {
        authViewModel.loginIntent.collect { intent ->
            launcher.launch(intent)
        }
    }

    // Default to Main Dashboard
    val startDestination = Screen.MainContainer.route

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Screen.UrlSetup.route) {
            UrlSetupScreen(
                onUrlSaved = {
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.UrlSetup.route) { inclusive = true }
                    }
                }
            )
        }
        composable(Screen.Login.route) {
            LoginScreen(
                onLoginClick = { authViewModel.login() }
            )
        }
        composable(Screen.MainContainer.route) {
            MainScreen(
                isAuthorized = isAuthorized,
                onNavigateToSettings = {
                    navController.navigate(Screen.UrlSetup.route)
                },
                onLogout = {
                    authViewModel.logout()
                }
            )
        }
    }

    // Redirect to Main on authorization success if currently on Login
    LaunchedEffect(isAuthorized) {
        if (isAuthorized && navController.currentDestination?.route == Screen.Login.route) {
            navController.navigate(Screen.MainContainer.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
        }
    }
}
