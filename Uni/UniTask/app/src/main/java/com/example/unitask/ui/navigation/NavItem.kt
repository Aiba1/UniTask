package com.example.unitask.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.ui.graphics.vector.ImageVector

data class NavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

val bottomNavItems: List<NavItem> = listOf(
    NavItem(Screen.Home, "Home", Icons.Outlined.Home),
    NavItem(Screen.Schedule, "Schedule", Icons.Outlined.CalendarToday),
    NavItem(Screen.Tasks, "Tasks", Icons.Outlined.TaskAlt),
    NavItem(Screen.Classes, "Classes", Icons.AutoMirrored.Outlined.MenuBook)
)
