package com.example.unitask.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.SearchOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unitask.R
import com.example.unitask.presentation.viewmodel.TaskDetailUiState
import com.example.unitask.presentation.viewmodel.TaskDetailViewModel
import com.example.unitask.ui.components.AppSnackbar
import com.example.unitask.ui.components.AppTimePickerDialog
import com.example.unitask.ui.components.EmptyState
import com.example.unitask.ui.components.ErrorState
import com.example.unitask.ui.components.LoadingState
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

@OptIn(ExperimentalMaterial3Api::class)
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
            TopAppBar(
                title = { Text(stringResource(R.string.task_detail_title)) },
                navigationIcon = {
                    IconButton(onClick = onBackClick) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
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
        ) {
            when {
                uiState.isLoading -> LoadingState(Modifier.fillMaxSize())

                uiState.isNotFound -> EmptyState(
                    icon = Icons.Outlined.SearchOff,
                    text = stringResource(R.string.task_not_found),
                    modifier = Modifier.fillMaxSize()
                )

                uiState.loadErrorRes != null -> ErrorState(
                    message = stringResource(uiState.loadErrorRes),
                    onRetry = onRetry,
                    modifier = Modifier.fillMaxSize()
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
        val timeParts = uiState.time.split(":").map { it.trim().toIntOrNull() }
        AppTimePickerDialog(
            title = stringResource(R.string.task_detail_select_time),
            initialHour = timeParts.getOrNull(0)?.takeIf { it in 0..23 } ?: 12,
            initialMinute = timeParts.getOrNull(1)?.takeIf { it in 0..59 } ?: 0,
            onDismiss = onDismissTimePicker,
            onTimeSelected = { _, _, formattedTime -> onTimeSelected(formattedTime) }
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
        OutlinedTextField(
            value = uiState.title,
            onValueChange = onTitleChange,
            label = { Text(stringResource(R.string.task_detail_name_label)) },
            isError = uiState.titleErrorRes != null,
            supportingText = uiState.titleErrorRes?.let { res -> { Text(stringResource(res)) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Done
            ),
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = uiState.time,
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.task_detail_time_label)) },
            trailingIcon = {
                IconButton(onClick = onTimeClick) {
                    Icon(
                        imageVector = Icons.Outlined.Schedule,
                        contentDescription = stringResource(R.string.task_detail_select_time),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.medium,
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
