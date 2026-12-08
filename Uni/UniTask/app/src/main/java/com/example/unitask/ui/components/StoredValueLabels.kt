package com.example.unitask.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.example.unitask.R

/*
 * Days are stored in Firestore and topics are sent to OpenLibrary as English text. These values must
 * not change with the language of the app, so only their labels come from the resources.
 */

val DAYS_OF_WEEK = listOf("Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday")

val BOOK_TOPICS = listOf("Computer Science", "Mathematics", "Programming", "History")

@Composable
fun dayLabel(day: String): String = when (day) {
    "Monday" -> stringResource(R.string.day_monday)
    "Tuesday" -> stringResource(R.string.day_tuesday)
    "Wednesday" -> stringResource(R.string.day_wednesday)
    "Thursday" -> stringResource(R.string.day_thursday)
    "Friday" -> stringResource(R.string.day_friday)
    "Saturday" -> stringResource(R.string.day_saturday)
    "Sunday" -> stringResource(R.string.day_sunday)
    else -> day
}

@Composable
fun topicLabel(topic: String): String = when (topic) {
    "Computer Science" -> stringResource(R.string.topic_computer_science)
    "Mathematics" -> stringResource(R.string.topic_mathematics)
    "Programming" -> stringResource(R.string.topic_programming)
    "History" -> stringResource(R.string.topic_history)
    else -> topic
}
