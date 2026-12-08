package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.TaskRepository

class GetTaskByIdUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(taskId: String): TaskItem? = taskRepository.getTaskById(taskId)
}
