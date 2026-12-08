package com.example.unitask.domain.usecase

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.repository.TaskRepository

class AddTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(title: String, time: String) {
        val trimmedTitle = title.trim()
        val trimmedTime = time.trim()
        if (trimmedTitle.isEmpty()) {
            throw AppException(AppError.EMPTY_TITLE)
        }
        taskRepository.addTask(trimmedTitle, trimmedTime)
    }
}
