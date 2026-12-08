package com.example.unitask.domain.usecase

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.repository.TaskRepository

class UpdateTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String, title: String, time: String) {
        val trimmedTitle = title.trim()
        val trimmedTime = time.trim()
        if (trimmedTitle.isEmpty()) {
            throw AppException(AppError.EMPTY_TITLE)
        }
        taskRepository.updateTask(taskId, trimmedTitle, trimmedTime)
    }
}
