package com.example.unitask.data.mapper

import com.example.unitask.data.remote.dto.ClassDto
import com.example.unitask.domain.model.ClassItem

fun ClassDto.toDomain(): ClassItem = ClassItem(
    id = id,
    day = day,
    time = time,
    title = title,
    room = room
)

fun ClassItem.toDto(): ClassDto = ClassDto(
    id = id,
    day = day,
    time = time,
    title = title,
    room = room
)
