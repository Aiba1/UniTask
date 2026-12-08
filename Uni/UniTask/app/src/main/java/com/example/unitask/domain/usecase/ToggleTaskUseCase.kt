package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.TaskRepository

class ToggleTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String, currentCompletedState: Boolean) {
        taskRepository.toggleTask(taskId, currentCompletedState)
    }
}
