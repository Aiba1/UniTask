package com.example.unitask.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.EventBusy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.unitask.R
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.ScheduleUiState
import com.example.unitask.presentation.viewmodel.ScheduleViewModel
import com.example.unitask.ui.components.AddClassDialog
import com.example.unitask.ui.components.AddFab
import com.example.unitask.ui.components.AppSnackbar
import com.example.unitask.ui.components.DAYS_OF_WEEK
import com.example.unitask.ui.components.ListStateContent
import com.example.unitask.ui.components.UiEventEffect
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
        snackbarHost = snackbarHost,
        floatingActionButton = {
            AddFab(contentDescription = "Add class", onClick = onAddClick)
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
    var selectedDay by remember { mutableStateOf("Monday") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = Spacing.large, vertical = Spacing.medium)
    ) {
        Text(
            text = "Schedule by Days",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(bottom = Spacing.medium)
        )

        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(Spacing.small),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = Spacing.default)
        ) {
            items(DAYS_OF_WEEK) { day ->
                val isSelected = selectedDay == day
                val bg = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface
                val textColor = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = bg,
                    modifier = Modifier
                        .defaultMinSize(minWidth = Spacing.minTouchTarget, minHeight = Spacing.minTouchTarget)
                        .clickable { selectedDay = day }
                ) {
                    Text(
                        text = day,
                        fontSize = 13.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = textColor,
                        modifier = Modifier.padding(horizontal = Spacing.medium, vertical = Spacing.small)
                    )
                }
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
            emptyText = stringResource(R.string.schedule_empty_for_day, selectedDay),
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) { classes ->
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium)
            ) {
                items(classes, key = { it.id }) { classItem ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = Spacing.default, vertical = Spacing.medium),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = classItem.time,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = classItem.title,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = classItem.room,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            IconButton(
                                onClick = { onClassDelete(classItem.id) },
                                modifier = Modifier.defaultMinSize(minWidth = Spacing.minTouchTarget, minHeight = Spacing.minTouchTarget)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Delete,
                                    contentDescription = "Delete class",
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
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
