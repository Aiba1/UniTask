package com.example.unitask.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import com.example.unitask.R
import com.example.unitask.ui.theme.Spacing

@Composable
fun AddTaskDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onTaskAdd: (String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var time by rememberSaveable { mutableStateOf("12:00") }
    var isTitleMissing by rememberSaveable { mutableStateOf(false) }
    var showTimePicker by rememberSaveable { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_task_title)) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(Spacing.medium)
            ) {
                TitleField(
                    value = title,
                    onValueChange = {
                        title = it
                        isTitleMissing = false
                    },
                    label = stringResource(R.string.task_detail_name_label),
                    errorText = stringResource(R.string.error_empty_title).takeIf { isTitleMissing },
                    imeAction = ImeAction.Done
                )
                TimeField(
                    value = time,
                    label = stringResource(R.string.task_detail_time_label),
                    iconDescription = stringResource(R.string.task_detail_select_time),
                    onClick = { showTimePicker = true },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { if (title.isBlank()) isTitleMissing = true else onTaskAdd(title, time) },
                enabled = !isSubmitting
            ) {
                Text(stringResource(R.string.action_add))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.action_cancel)) }
        },
        containerColor = MaterialTheme.colorScheme.surface
    )

    if (showTimePicker) {
        AppTimePickerDialog(
            title = stringResource(R.string.task_detail_select_time),
            initialTime = time,
            onDismiss = { showTimePicker = false },
            onTimeSelected = {
                time = it
                showTimePicker = false
            }
        )
    }
}
