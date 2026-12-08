package com.example.unitask.ui.navigation

import android.util.Log
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.unitask.presentation.viewmodel.AuthViewModel
import com.example.unitask.ui.screens.HomeScreen
import com.example.unitask.ui.screens.LoginScreen
import org.koin.androidx.compose.koinViewModel

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = koinViewModel()
) {
    val uid by authViewModel.uid.collectAsState()
    val navController = rememberNavController()

    val startDestination = remember {
        if (authViewModel.currentUserId != null) "main" else "login"
    }

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentBackStackEntry?.destination?.route

    LaunchedEffect(uid) {
        Log.d("Auth", "uid=$uid")
        if (uid == null && currentRoute != "login") {
            navController.navigate("login") {
                popUpTo(0) { inclusive = true }
            }
        } else if (uid != null && currentRoute != "main") {
            navController.navigate("main") {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable("login") {
            LoginScreen(viewModel = authViewModel)
        }
        composable("main") {
            HomeScreen(authViewModel = authViewModel)
        }
    }
}
