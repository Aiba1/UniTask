package com.example.unitask.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unitask.R
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.ScheduleUiState
import com.example.unitask.presentation.viewmodel.ScheduleViewModel
import com.example.unitask.ui.components.AddClassDialog
import com.example.unitask.ui.components.AddFab
import com.example.unitask.ui.components.AppSnackbar
import com.example.unitask.ui.components.AppTopBar
import com.example.unitask.ui.components.ClassCard
import com.example.unitask.ui.components.DAYS_OF_WEEK
import com.example.unitask.ui.components.ListStateContent
import com.example.unitask.ui.components.SelectableChip
import com.example.unitask.ui.components.UiEventEffect
import com.example.unitask.ui.components.dayLabel
import com.example.unitask.ui.theme.Spacing
import com.example.unitask.ui.theme.UniTaskTheme
import org.koin.androidx.compose.koinViewModel

@Composable
fun ScheduleRoute(
    snackbar: AppSnackbar,
    viewModel: ScheduleViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    UiEventEffect(viewModel.events, snackbar)

    ScheduleScreen(
        uiState = uiState,
        snackbarHost = snackbar::Host,
        onRetry = viewModel::onRetry,
        onClassDelete = viewModel::onClassDelete,
        onAddClick = viewModel::onAddClick,
        onDismissDialog = viewModel::onDismissDialog,
        onClassAdd = viewModel::onClassAdd
    )
}

@Composable
fun ScheduleScreen(
    uiState: ScheduleUiState,
    onRetry: () -> Unit,
    onClassDelete: (String) -> Unit,
    onAddClick: () -> Unit,
    onDismissDialog: () -> Unit,
    onClassAdd: (String, String, String, String) -> Unit,
    modifier: Modifier = Modifier,
    snackbarHost: @Composable () -> Unit = {}
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = { AppTopBar(title = stringResource(R.string.schedule_title)) },
        snackbarHost = snackbarHost,
        floatingActionButton = {
            AddFab(contentDescription = stringResource(R.string.add_class_title), onClick = onAddClick)
        }
    ) { innerPadding ->
        ScheduleContent(
            classesState = uiState.classesState,
            onRetry = onRetry,
            onClassDelete = onClassDelete,
            modifier = Modifier.padding(innerPadding)
        )
    }

    if (uiState.showAddDialog) {
        AddClassDialog(
            isSubmitting = uiState.isAdding,
            onDismiss = onDismissDialog,
            onClassAdd = onClassAdd
        )
    }
}

@Composable
private fun ScheduleContent(
    classesState: UiState<List<ClassItem>>,
    onRetry: () -> Unit,
    onClassDelete: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedDay by rememberSaveable { mutableStateOf(DAYS_OF_WEEK.first()) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.large)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(DAYS_OF_WEEK) { day ->
                SelectableChip(
                    text = dayLabel(day),
                    isSelected = selectedDay == day,
                    onClick = { selectedDay = day }
                )
            }
        }

        val dayState = when (classesState) {
            is UiState.Success -> UiState.Success(
                classesState.data.filter { it.day.equals(selectedDay, ignoreCase = true) }
            )
            else -> classesState
        }

        ListStateContent(
            state = dayState,
            emptyIcon = Icons.Outlined.EventBusy,
            emptyText = stringResource(R.string.schedule_empty_for_day, dayLabel(selectedDay)),
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { classes ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(top = Spacing.small, bottom = Spacing.fabClearance),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium)
            ) {
                items(classes, key = { it.id }) { classItem ->
                    ClassCard(
                        classItem = classItem,
                        onDelete = { onClassDelete(classItem.id) },
                        showDay = false,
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
fun ScheduleScreenPreview() {
    UniTaskTheme {
        Surface {
            ScheduleScreen(
                uiState = ScheduleUiState(
                    classesState = UiState.Success(
                        listOf(ClassItem("1", "Monday", "09:00 – 10:20", "Mobile Dev", "Room 305"))
                    )
                ),
                onRetry = {},
                onClassDelete = {},
                onAddClick = {},
                onDismissDialog = {},
                onClassAdd = { _, _, _, _ -> }
            )
        }
    }
}
