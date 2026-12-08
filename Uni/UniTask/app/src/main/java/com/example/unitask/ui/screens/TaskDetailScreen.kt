package com.example.unitask.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unitask.R
import com.example.unitask.presentation.viewmodel.TaskDetailUiState
import com.example.unitask.presentation.viewmodel.TaskDetailViewModel
import com.example.unitask.ui.components.AppSnackbar
import com.example.unitask.ui.components.AppTimePickerDialog
import com.example.unitask.ui.components.AppTopBar
import com.example.unitask.ui.components.EmptyState
import com.example.unitask.ui.components.ErrorState
import com.example.unitask.ui.components.LoadingState
import com.example.unitask.ui.components.TimeField
import com.example.unitask.ui.components.TitleField
import com.example.unitask.ui.components.UiEventEffect
import com.example.unitask.ui.theme.Spacing
import com.example.unitask.ui.theme.UniTaskTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun TaskDetailRoute(
    onBackClick: () -> Unit,
    snackbar: AppSnackbar,
    viewModel: TaskDetailViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UiEventEffect(viewModel.events, snackbar, onNavigateBack = onBackClick)

    TaskDetailScreen(
        uiState = uiState,
        snackbarHost = snackbar::Host,
        onBackClick = onBackClick,
        onRetry = viewModel::onRetry,
        onTitleChange = viewModel::onTitleChange,
        onTimeClick = viewModel::onTimeClick,
        onTimeSelected = viewModel::onTimeSelected,
        onDismissTimePicker = viewModel::onDismissTimePicker,
        onSaveClick = viewModel::onSaveClick,
        onDeleteClick = viewModel::onDeleteClick
    )
}

@Composable
fun TaskDetailScreen(
    uiState: TaskDetailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onTitleChange: (String) -> Unit,
    onTimeClick: () -> Unit,
    onTimeSelected: (String) -> Unit,
    onDismissTimePicker: () -> Unit,
    onSaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        snackbarHost = snackbarHost,
        topBar = {
            AppTopBar(
                title = stringResource(R.string.task_detail_title),
                onBackClick = onBackClick,
                actions = {
                    if (uiState.isTaskLoaded) {
                        IconButton(onClick = onDeleteClick, enabled = uiState.canSubmit) {
                            Icon(
                                imageVector = Icons.Outlined.Delete,
                                contentDescription = stringResource(R.string.task_detail_delete)
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .consumeWindowInsets(innerPadding)
                .imePadding()
        ) {
            when {
                uiState.isLoading -> LoadingState(Modifier.fillMaxSize())

                uiState.isNotFound -> EmptyState(
                    icon = Icons.Outlined.SearchOff,
                    text = stringResource(R.string.task_not_found),
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )

                uiState.loadErrorRes != null -> ErrorState(
                    message = stringResource(uiState.loadErrorRes),
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                )

                else -> TaskEditForm(
                    uiState = uiState,
                    onTitleChange = onTitleChange,
                    onTimeClick = onTimeClick,
                    onCancelClick = onBackClick,
                    onSaveClick = onSaveClick
                )
            }
        }
    }

    if (uiState.showTimePicker) {
        AppTimePickerDialog(
            title = stringResource(R.string.task_detail_select_time),
            initialTime = uiState.time,
            onDismiss = onDismissTimePicker,
            onTimeSelected = onTimeSelected
        )
    }
}

@Composable
private fun TaskEditForm(
    uiState: TaskDetailUiState,
    onTitleChange: (String) -> Unit,
    onTimeClick: () -> Unit,
    onCancelClick: () -> Unit,
    onSaveClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(Spacing.large),
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        TitleField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = stringResource(R.string.task_detail_name_label),
            errorText = uiState.titleErrorRes?.let { stringResource(it) },
            imeAction = ImeAction.Done
        )

        TimeField(
            value = uiState.time,
            label = stringResource(R.string.task_detail_time_label),
            iconDescription = stringResource(R.string.task_detail_select_time),
            onClick = onTimeClick,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(Spacing.medium)
        ) {
            OutlinedButton(
                onClick = onCancelClick,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Spacing.minTouchTarget)
            ) {
                Text(stringResource(R.string.action_cancel))
            }
            Button(
                onClick = onSaveClick,
                enabled = uiState.canSubmit,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = Spacing.minTouchTarget)
            ) {
                if (uiState.isSubmitting) {
                    CircularProgressIndicator(modifier = Modifier.size(Spacing.large))
                } else {
                    Text(stringResource(R.string.task_detail_save))
                }
            }
        }
    }
}

@Preview(name = "Light Mode", showBackground = true, widthDp = 390, heightDp = 840)
@Preview(name = "Dark Mode", showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES, widthDp = 390, heightDp = 840)
@Composable
fun TaskDetailScreenPreview() {
    UniTaskTheme {
        TaskDetailScreen(
            uiState = TaskDetailUiState(
                title = "Practice Mobile Dev coding",
                time = "14:00",
                isLoading = false
            ),
            onBackClick = {},
            onRetry = {},
            onTitleChange = {},
            onTimeClick = {},
            onTimeSelected = {},
            onDismissTimePicker = {},
            onSaveClick = {},
            onDeleteClick = {}
        )
    }
}
