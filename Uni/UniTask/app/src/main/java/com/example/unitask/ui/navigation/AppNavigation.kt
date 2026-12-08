package com.example.unitask.ui.navigation

import androidx.compose.animation.AnimatedContentTransitionScope.SlideDirection
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.unitask.presentation.viewmodel.AuthViewModel
import com.example.unitask.presentation.viewmodel.SessionViewModel
import com.example.unitask.ui.components.BottomNavigationBar
import com.example.unitask.ui.components.GridBackgroundLines
import com.example.unitask.ui.components.NotificationPermissionEffect
import com.example.unitask.ui.components.rememberAppSnackbar
import com.example.unitask.ui.screens.ClassesRoute
import com.example.unitask.ui.screens.DashboardRoute
import com.example.unitask.ui.screens.LoginRoute
import com.example.unitask.ui.screens.ScheduleRoute
import com.example.unitask.ui.screens.SettingsRoute
import com.example.unitask.ui.screens.TaskDetailRoute
import com.example.unitask.ui.screens.TasksRoute
import org.koin.androidx.compose.koinViewModel

/**
 * [authViewModel] is deliberately scoped to the activity, not to the login destination: Firebase
 * reports the new user before sign-up has saved the profile name and FCM token, so a ViewModel
 * cleared by leaving the login screen would cancel that work.
 */
@Composable
fun AppNavigation(
    sessionViewModel: SessionViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel()
) {
    val session by sessionViewModel.uiState.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbar = rememberAppSnackbar()
    val startRoute = rememberSaveable {
        if (session.isSignedIn) Screen.Home.route else Screen.Login.route
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val isTopLevel = bottomNavItems.any { it.screen.route == currentRoute }

    LaunchedEffect(session.userId, currentRoute) {
        // Scaffold composes NavHost during layout, so the graph does not exist on the first pass.
        if (currentRoute == null) return@LaunchedEffect
        val isOnLogin = currentRoute == Screen.Login.route
        if (session.isSignedIn && isOnLogin) {
            navController.navigateClearingBackStack(Screen.Home)
        } else if (!session.isSignedIn && !isOnLogin) {
            navController.clearSavedTabs()
            navController.navigateClearingBackStack(Screen.Login)
        }
    }

    LaunchedEffect(currentRoute) {
        Screen.all.find { it.route == currentRoute }
            ?.let { sessionViewModel.onScreenShown(it.analyticsName) }
    }

    if (session.isSignedIn) {
        NotificationPermissionEffect()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        // Destinations handle system bar insets themselves.
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        bottomBar = {
            AnimatedVisibility(
                visible = isTopLevel,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                BottomNavigationBar(
                    items = bottomNavItems,
                    currentRoute = currentRoute,
                    onItemClick = { navController.navigateToTab(it.screen) }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
        ) {
            GridBackgroundLines()

            NavHost(
                navController = navController,
                startDestination = startRoute,
                enterTransition = { fadeIn() },
                exitTransition = { fadeOut() }
            ) {
                composable(Screen.Login.route) {
                    LoginRoute(viewModel = authViewModel)
                }
                composable(Screen.Home.route) {
                    DashboardRoute(
                        snackbar = snackbar,
                        onNavigateToTasks = { navController.navigateToTab(Screen.Tasks) },
                        onNavigateToSchedule = { navController.navigateToTab(Screen.Schedule) },
                        onSettingsClick = {
                            navController.navigate(Screen.Settings.route) { launchSingleTop = true }
                        },
                        onSignOutClick = sessionViewModel::onSignOutClick
                    )
                }
                composable(Screen.Schedule.route) {
                    ScheduleRoute(snackbar = snackbar)
                }
                composable(Screen.Tasks.route) {
                    TasksRoute(
                        snackbar = snackbar,
                        onTaskClick = { taskId ->
                            navController.navigate(Screen.TaskDetail.createRoute(taskId)) {
                                launchSingleTop = true
                            }
                        }
                    )
                }
                composable(Screen.Classes.route) {
                    ClassesRoute(snackbar = snackbar)
                }
                composable(
                    route = Screen.Settings.route,
                    enterTransition = { slideIntoContainer(SlideDirection.Start) + fadeIn() },
                    popExitTransition = { slideOutOfContainer(SlideDirection.End) + fadeOut() }
                ) {
                    SettingsRoute(
                        snackbar = snackbar,
                        onBackClick = {
                            navController.popBackStack(Screen.Settings.route, inclusive = true)
                        }
                    )
                }
                composable(
                    route = Screen.TaskDetail.route,
                    arguments = listOf(
                        navArgument(Screen.TaskDetail.ARG_TASK_ID) { type = NavType.StringType }
                    ),
                    enterTransition = { slideIntoContainer(SlideDirection.Start) + fadeIn() },
                    popExitTransition = { slideOutOfContainer(SlideDirection.End) + fadeOut() }
                ) {
                    TaskDetailRoute(
                        snackbar = snackbar,
                        // Popping by route makes a double tap harmless.
                        onBackClick = {
                            navController.popBackStack(Screen.TaskDetail.route, inclusive = true)
                        }
                    )
                }
            }
        }
    }
}

/** Home is always the root of the signed-in back stack; other tabs sit on top of it. */
private fun NavHostController.navigateToTab(screen: Screen) {
    if (screen == Screen.Home) {
        popBackStack(Screen.Home.route, inclusive = false, saveState = true)
        return
    }
    navigate(screen.route) {
        // Not findStartDestination(): after a fresh login the graph starts at the login screen.
        popUpTo(Screen.Home.route) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

private fun NavHostController.navigateClearingBackStack(screen: Screen) {
    navigate(screen.route) {
        popUpTo(graph.id) { inclusive = true }
        launchSingleTop = true
    }
}

/** Drops saved tab state so the next user does not see the previous user's screens. */
private fun NavHostController.clearSavedTabs() {
    bottomNavItems
        .filter { it.screen != Screen.Home }
        .forEach { clearBackStack(it.screen.route) }
}
