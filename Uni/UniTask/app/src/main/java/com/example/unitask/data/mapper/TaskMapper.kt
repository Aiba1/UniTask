package com.example.unitask.data.mapper

import com.example.unitask.data.remote.dto.TaskDto
import com.example.unitask.domain.model.TaskItem

fun TaskDto.toDomain(): TaskItem = TaskItem(
    id = id,
    title = title,
    time = time,
    isCompleted = isCompleted
)

fun TaskItem.toDto(): TaskDto = TaskDto(
    id = id,
    title = title,
    time = time,
    isCompleted = isCompleted
)
