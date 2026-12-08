package com.example.unitask.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unitask.R
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.DashboardUiState
import com.example.unitask.presentation.viewmodel.DashboardViewModel
import com.example.unitask.ui.components.AppSnackbar
import com.example.unitask.ui.components.HeroSection
import com.example.unitask.ui.components.NearbyLibrariesSection
import com.example.unitask.ui.components.RecommendedBooksSection
import com.example.unitask.ui.components.TodayClassesSection
import com.example.unitask.ui.components.TodayProgressCard
import com.example.unitask.ui.components.TodayTasksSection
import com.example.unitask.ui.components.TopHeaderBar
import com.example.unitask.ui.components.UiEventEffect
import com.example.unitask.ui.theme.Spacing
import com.example.unitask.ui.theme.UniTaskTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun DashboardRoute(
    onNavigateToTasks: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignOutClick: () -> Unit,
    snackbar: AppSnackbar,
    viewModel: DashboardViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UiEventEffect(viewModel.events, snackbar)

    DashboardScreen(
        uiState = uiState,
        snackbarHost = snackbar::Host,
        onTaskToggle = viewModel::onTaskToggle,
        onRetryTasks = viewModel::onRetryTasks,
        onRetryClasses = viewModel::onRetryClasses,
        onNavigateToTasks = onNavigateToTasks,
        onNavigateToSchedule = onNavigateToSchedule,
        onSettingsClick = onSettingsClick,
        onSignOutClick = onSignOutClick,
        onBookTopicSelected = viewModel::onBookTopicSelected,
        onRetryFetchBooks = viewModel::onRetryBooks,
        onFetchLibraries = viewModel::onFetchLibraries,
        onPermissionDenied = viewModel::onLocationPermissionDenied
    )
}

@Composable
fun DashboardScreen(
    uiState: DashboardUiState,
    onTaskToggle: (String, Boolean) -> Unit,
    onRetryTasks: () -> Unit,
    onRetryClasses: () -> Unit,
    onNavigateToTasks: () -> Unit,
    onNavigateToSchedule: () -> Unit,
    onSettingsClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onBookTopicSelected: (String) -> Unit,
    onRetryFetchBooks: () -> Unit,
    onFetchLibraries: () -> Unit,
    onPermissionDenied: (canAskAgain: Boolean) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    val studentName = uiState.studentName ?: stringResource(R.string.profile_default_name)

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            TopHeaderBar(
                studentName = studentName,
                onSettingsClick = onSettingsClick,
                onSignOutClick = onSignOutClick
            )
        },
        snackbarHost = snackbarHost
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = Spacing.large, vertical = Spacing.medium),
            verticalArrangement = Arrangement.spacedBy(Spacing.large)
        ) {
            HeroSection(studentName = studentName)

            TodayProgressCard(
                completedCount = uiState.completedCount,
                totalCount = uiState.totalCount,
                progress = uiState.progressFraction
            )

            TodayTasksSection(
                tasksState = uiState.tasksState,
                onRetry = onRetryTasks,
                onTaskToggle = onTaskToggle,
                onViewAllClick = onNavigateToTasks
            )

            TodayClassesSection(
                classesState = uiState.classesState,
                onRetry = onRetryClasses,
                onViewAllClick = onNavigateToSchedule
            )

            NearbyLibrariesSection(
                librariesState = uiState.librariesState,
                locationDenial = uiState.locationDenial,
                onFetchLibraries = onFetchLibraries,
                onPermissionDenied = onPermissionDenied
            )

            RecommendedBooksSection(
                booksState = uiState.booksState,
                isShowingOfflineData = uiState.isShowingOfflineBooks,
                selectedTopic = uiState.selectedBookTopic,
                onTopicSelected = onBookTopicSelected,
                onRetry = onRetryFetchBooks
            )

            Spacer(modifier = Modifier.height(Spacing.default))
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, widthDp = 390, heightDp = 840)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 840)
@Composable
fun DashboardScreenPreview() {
    UniTaskTheme {
        Surface {
            DashboardScreen(
                uiState = DashboardUiState(
                    studentName = "User",
                    tasksState = UiState.Success(
                        listOf(
                            TaskItem("1", "Practice coding for 30 min", "23:30", true),
                            TaskItem("2", "Practice database", "12:00", false)
                        )
                    ),
                    classesState = UiState.Success(
                        listOf(ClassItem("1", "Monday", "09:00 – 10:20", "Mobile Dev", "Room 305"))
                    ),
                    booksState = UiState.Success(emptyList()),
                    librariesState = UiState.Success(emptyList())
                ),
                onTaskToggle = { _, _ -> },
                onRetryTasks = {},
                onRetryClasses = {},
                onNavigateToTasks = {},
                onNavigateToSchedule = {},
                onSettingsClick = {},
                onSignOutClick = {},
                onBookTopicSelected = {},
                onRetryFetchBooks = {},
                onFetchLibraries = {},
                onPermissionDenied = {}
            )
        }
    }
}
