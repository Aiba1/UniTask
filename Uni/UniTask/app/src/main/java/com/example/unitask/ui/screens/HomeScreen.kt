package com.example.unitask.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import android.util.Log
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.AuthViewModel
import com.example.unitask.presentation.viewmodel.BooksUiState
import com.example.unitask.presentation.viewmodel.MainViewModel
import com.example.unitask.ui.components.AddClassDialog
import com.example.unitask.ui.components.AddTaskDialog
import com.example.unitask.ui.components.BottomNavigationBar
import com.example.unitask.ui.components.GridBackgroundLines
import com.example.unitask.ui.components.TopHeaderBar
import com.example.unitask.ui.theme.Spacing
import com.example.unitask.ui.theme.UniTaskTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = koinViewModel(),
    authViewModel: AuthViewModel = koinViewModel()
) {
    val context = LocalContext.current
    val studentName = authViewModel.currentUser?.displayName ?: "Student"

    val currentTab = viewModel.currentTab

    LaunchedEffect(currentTab) {
        viewModel.logScreen(currentTab)
    }

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        val permissionLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { isGranted ->
            Log.d("FCM", "POST_NOTIFICATIONS granted=$isGranted")
        }

        LaunchedEffect(Unit) {
            if (ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    val tasksUiState by viewModel.tasksState.collectAsState()
    val classesUiState by viewModel.classesState.collectAsState()

    val tasksList = (tasksUiState as? UiState.Success)?.data ?: emptyList()
    val classesList = (classesUiState as? UiState.Success)?.data ?: emptyList()

    val completedCount = tasksList.count { it.isCompleted }
    val totalCount = tasksList.size
    val progressFraction = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f

    BackHandler(enabled = viewModel.navigationStack.size > 1) {
        viewModel.popBackStack()
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            BottomNavigationBar(
                selectedTab = currentTab,
                onTabSelected = { viewModel.navigateTo(it) }
            )
        },
        floatingActionButton = {
            if (currentTab == "Tasks") {
                FloatingActionButton(
                    onClick = { viewModel.showAddTaskDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.defaultMinSize(minWidth = Spacing.minTouchTarget, minHeight = Spacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Task",
                        modifier = Modifier.size(28.dp)
                    )
                }
            } else if (currentTab == "Schedule" || currentTab == "Classes") {
                FloatingActionButton(
                    onClick = { viewModel.showAddClassDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = CircleShape,
                    modifier = Modifier.defaultMinSize(minWidth = Spacing.minTouchTarget, minHeight = Spacing.minTouchTarget)
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add Class",
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(MaterialTheme.colorScheme.background)
        ) {
            GridBackgroundLines()

            Column(
                modifier = Modifier.fillMaxSize()
            ) {
                TopHeaderBar(
                    studentName = studentName,
                    onSignOutClick = { authViewModel.signOut() }
                )

                when (currentTab) {
                    "Home" -> {
                        DashboardScreen(
                            studentName = studentName,
                            completedCount = completedCount,
                            totalCount = totalCount,
                            progressFraction = progressFraction,
                            tasks = tasksList,
                            classes = classesList,
                            booksState = viewModel.booksState,
                            selectedBookTopic = viewModel.selectedBookTopic,
                            librariesState = viewModel.librariesState,
                            onTaskToggle = { taskId, isCompleted -> viewModel.toggleTask(taskId, isCompleted) },
                            onNavigateToTasks = { viewModel.navigateTo("Tasks") },
                            onNavigateToClasses = { viewModel.navigateTo("Schedule") },
                            onBookTopicSelected = { viewModel.loadBooks(it) },
                            onRetryFetchBooks = { viewModel.loadBooks() },
                            onFetchLibraries = { viewModel.fetchNearbyLibraries(context) },
                            onPermissionDenied = { viewModel.onLocationPermissionDenied() }
                        )
                    }

                    "Schedule" -> {
                        ScheduleScreen(
                            classes = classesList,
                            onClassDelete = { classId -> viewModel.deleteClass(classId) }
                        )
                    }

                    "Tasks" -> {
                        TasksScreen(
                            uiState = tasksUiState,
                            onTaskToggle = { taskId, isCompleted -> viewModel.toggleTask(taskId, isCompleted) },
                            onTaskDelete = { taskId -> viewModel.deleteTask(taskId) }
                        )
                    }

                    "Classes" -> {
                        ClassesScreen(
                            classes = classesList,
                            onClassDelete = { classId -> viewModel.deleteClass(classId) }
                        )
                    }
                }
            }
        }

        if (viewModel.showAddTaskDialog) {
            AddTaskDialog(
                onDismiss = { viewModel.showAddTaskDialog = false },
                onTaskAdd = { title, time -> viewModel.addTask(title, time) }
            )
        }

        if (viewModel.showAddClassDialog) {
            AddClassDialog(
                onDismiss = { viewModel.showAddClassDialog = false },
                onClassAdd = { title, time, room, day -> viewModel.addClass(title, time, room, day) }
            )
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, widthDp = 390, heightDp = 840)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 840)
@Composable
fun HomeScreenPreview() {
    UniTaskTheme {
        Surface(modifier = Modifier.fillMaxSize()) {
            DashboardScreen(
                studentName = "Alex",
                completedCount = 2,
                totalCount = 4,
                progressFraction = 0.5f,
                tasks = emptyList(),
                classes = emptyList(),
                booksState = BooksUiState.Success(emptyList()),
                selectedBookTopic = "Computer Science",
                librariesState = UiState.Success(emptyList()),
                onTaskToggle = { _, _ -> },
                onNavigateToTasks = {},
                onNavigateToClasses = {},
                onBookTopicSelected = {},
                onRetryFetchBooks = {},
                onFetchLibraries = {},
                onPermissionDenied = {}
            )
        }
    }
}
