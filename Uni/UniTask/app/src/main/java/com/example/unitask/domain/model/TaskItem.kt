package com.example.unitask.domain.model

data class TaskItem(
    val id: String = "",
    val title: String = "",
    val time: String = "",
    val isCompleted: Boolean = false
)
