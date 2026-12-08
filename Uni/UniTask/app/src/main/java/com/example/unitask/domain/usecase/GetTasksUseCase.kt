package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class GetTasksUseCase(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(): Flow<List<TaskItem>> = taskRepository.getTasksFlow()
}
