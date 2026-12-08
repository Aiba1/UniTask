package com.example.unitask.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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

val DAYS_OF_WEEK = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

private enum class ClassTime { START, END }

@Composable
fun AddClassDialog(
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onClassAdd: (String, String, String, String) -> Unit
) {
    var title by rememberSaveable { mutableStateOf("") }
    var isTitleMissing by rememberSaveable { mutableStateOf(false) }
    var startTime by rememberSaveable { mutableStateOf("09:00") }
    var endTime by rememberSaveable { mutableStateOf("10:20") }
    var room by rememberSaveable { mutableStateOf("") }
    var selectedDay by rememberSaveable { mutableStateOf(DAYS_OF_WEEK.first()) }
    var pickedTime by rememberSaveable { mutableStateOf<ClassTime?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.add_class_title)) },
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
                    label = stringResource(R.string.class_name_label),
                    errorText = stringResource(R.string.error_empty_title).takeIf { isTitleMissing },
                    imeAction = ImeAction.Next
                )
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    TimeField(
                        value = startTime,
                        label = stringResource(R.string.class_start_label),
                        iconDescription = stringResource(R.string.class_select_start),
                        onClick = { pickedTime = ClassTime.START },
                        modifier = Modifier.weight(1f)
                    )
                    TimeField(
                        value = endTime,
                        label = stringResource(R.string.class_end_label),
                        iconDescription = stringResource(R.string.class_select_end),
                        onClick = { pickedTime = ClassTime.END },
                        modifier = Modifier.weight(1f)
                    )
                }
                TitleField(
                    value = room,
                    onValueChange = { room = it },
                    label = stringResource(R.string.class_room_label),
                    imeAction = ImeAction.Done
                )
                Text(
                    text = stringResource(R.string.class_select_day),
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.small)) {
                    items(DAYS_OF_WEEK) { day ->
                        SelectableChip(
                            text = day.take(3),
                            isSelected = selectedDay == day,
                            onClick = { selectedDay = day }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isBlank()) {
                        isTitleMissing = true
                    } else {
                        onClassAdd(title, "$startTime – $endTime", room.ifBlank { "Room 101" }, selectedDay)
                    }
                },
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

    pickedTime?.let { target ->
        val isStart = target == ClassTime.START
        AppTimePickerDialog(
            title = stringResource(if (isStart) R.string.class_select_start else R.string.class_select_end),
            initialTime = if (isStart) startTime else endTime,
            onDismiss = { pickedTime = null },
            onTimeSelected = {
                if (isStart) startTime = it else endTime = it
                pickedTime = null
            }
        )
    }
}
