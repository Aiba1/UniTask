package com.example.unitask.ui.navigation

import androidx.annotation.StringRes
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.TaskAlt
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.unitask.R

data class NavItem(
    val screen: Screen,
    @param:StringRes val labelRes: Int,
    val icon: ImageVector
)

val bottomNavItems: List<NavItem> = listOf(
    NavItem(Screen.Home, R.string.home_title, Icons.Outlined.Home),
    NavItem(Screen.Schedule, R.string.schedule_title, Icons.Outlined.CalendarToday),
    NavItem(Screen.Tasks, R.string.tasks_title, Icons.Outlined.TaskAlt),
    NavItem(Screen.Classes, R.string.classes_title, Icons.AutoMirrored.Outlined.MenuBook)
)
