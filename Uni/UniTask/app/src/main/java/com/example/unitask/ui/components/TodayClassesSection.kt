package com.example.unitask.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.example.unitask.R
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.presentation.state.UiState
import com.example.unitask.ui.theme.Spacing

@Composable
fun TodayClassesSection(
    classesState: UiState<List<ClassItem>>,
    onRetry: () -> Unit,
    onViewAllClick: () -> Unit
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(Spacing.medium)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = stringResource(R.string.home_classes),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground
            )

            ViewAllButton(onClick = onViewAllClick)
        }

        SectionStateContent(
            state = classesState,
            emptyIcon = Icons.Outlined.School,
            emptyText = stringResource(R.string.classes_empty),
            onRetry = onRetry
        ) { classes ->
            Column(
                verticalArrangement = Arrangement.spacedBy(Spacing.small)
            ) {
                classes.take(4).forEach { classItem ->
                    ClassCard(classItem = classItem)
                }
            }
        }
    }
}
