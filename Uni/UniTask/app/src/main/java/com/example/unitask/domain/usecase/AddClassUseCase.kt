package com.example.unitask.domain.usecase

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.repository.TaskRepository

class AddClassUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(title: String, time: String, room: String, day: String) {
        val trimmedTitle = title.trim()
        if (trimmedTitle.isEmpty()) {
            throw AppException(AppError.EMPTY_TITLE)
        }
        taskRepository.addClass(trimmedTitle, time.trim(), room.trim(), day.trim())
    }
}
