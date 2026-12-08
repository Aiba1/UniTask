package com.example.unitask.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.TaskAlt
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
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.TasksUiState
import com.example.unitask.presentation.viewmodel.TasksViewModel
import com.example.unitask.ui.components.AddFab
import com.example.unitask.ui.components.AddTaskDialog
import com.example.unitask.ui.components.AppSnackbar
import com.example.unitask.ui.components.AppTopBar
import com.example.unitask.ui.components.ListStateContent
import com.example.unitask.ui.components.TaskCard
import com.example.unitask.ui.components.UiEventEffect
import com.example.unitask.ui.theme.Spacing
import com.example.unitask.ui.theme.UniTaskTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun TasksRoute(
    onTaskClick: (String) -> Unit,
    snackbar: AppSnackbar,
    viewModel: TasksViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UiEventEffect(viewModel.events, snackbar)

    TasksScreen(
        uiState = uiState,
        snackbarHost = snackbar::Host,
        onRetry = viewModel::onRetry,
        onTaskClick = onTaskClick,
        onTaskToggle = viewModel::onTaskToggle,
        onTaskDelete = viewModel::onTaskDelete,
        onAddClick = viewModel::onAddClick,
        onDismissDialog = viewModel::onDismissDialog,
        onTaskAdd = viewModel::onTaskAdd
    )
}

@Composable
fun TasksScreen(
    uiState: TasksUiState,
    onRetry: () -> Unit,
    onTaskClick: (String) -> Unit,
    onTaskToggle: (String, Boolean) -> Unit,
    onTaskDelete: (String) -> Unit,
    onAddClick: () -> Unit,
    onDismissDialog: () -> Unit,
    onTaskAdd: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = stringResource(R.string.tasks_title)) },
        snackbarHost = snackbarHost,
        floatingActionButton = {
            AddFab(contentDescription = stringResource(R.string.add_task_title), onClick = onAddClick)
        }
    ) { innerPadding ->
        TasksContent(
            tasksState = uiState.tasksState,
            onRetry = onRetry,
            onTaskClick = onTaskClick,
            onTaskToggle = onTaskToggle,
            onTaskDelete = onTaskDelete,
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (uiState.showAddDialog) {
        AddTaskDialog(
            isSubmitting = uiState.isAdding,
            onDismiss = onDismissDialog,
            onTaskAdd = onTaskAdd
        )
    }
}

@Composable
private fun TasksContent(
    tasksState: UiState<List<TaskItem>>,
    onRetry: () -> Unit,
    onTaskClick: (String) -> Unit,
    onTaskToggle: (String, Boolean) -> Unit,
    onTaskDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.large)
    ) {
        ListStateContent(
            state = tasksState,
            emptyIcon = Icons.Outlined.TaskAlt,
            emptyText = stringResource(R.string.tasks_empty),
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { tasks ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = Spacing.small, bottom = Spacing.fabClearance),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium)
            ) {
                items(tasks, key = { it.id }) { task ->
                    TaskCard(
                        task = task,
                        onClick = { onTaskClick(task.id) },
                        onToggle = { onTaskToggle(task.id, task.isCompleted) },
                        onDelete = { onTaskDelete(task.id) },
                        modifier = Modifier.animateItem()
                    )
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, widthDp = 390, heightDp = 840)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 840)
@Composable
fun TasksScreenPreview() {
    UniTaskTheme {
        Surface {
            TasksScreen(
                uiState = TasksUiState(
                    tasksState = UiState.Success(listOf(TaskItem("1", "Practice coding for 30 min", "23:30", true)))
                ),
                onRetry = {},
                onTaskClick = {},
                onTaskToggle = { _, _ -> },
                onTaskDelete = {},
                onAddClick = {},
                onDismissDialog = {},
                onTaskAdd = { _, _ -> }
            )
        }
    }
}
