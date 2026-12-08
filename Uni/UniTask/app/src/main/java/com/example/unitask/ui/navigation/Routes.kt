package com.example.unitask.ui.navigation

/** [analyticsName] is the screen name reported to Analytics; keep it stable. */
sealed class Screen(val route: String, val analyticsName: String) {
    data object Login : Screen("login", "Login")
    data object Home : Screen("home", "Home")
    data object Schedule : Screen("schedule", "Schedule")
    data object Tasks : Screen("tasks", "Tasks")
    data object Classes : Screen("classes", "Classes")
    data object Settings : Screen("settings", "Settings")
    data object TaskDetail : Screen("task_detail/{taskId}", "TaskDetail") {
        const val ARG_TASK_ID = "taskId"
        fun createRoute(taskId: String): String = "task_detail/$taskId"
    }

    companion object {
        // Lazy: nested objects are not initialised yet while Screen itself is being initialised.
        val all: List<Screen> by lazy { listOf(Login, Home, Schedule, Tasks, Classes, Settings, TaskDetail) }
    }
}
