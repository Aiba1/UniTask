package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.TaskRepository

class AddTaskUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(title: String, time: String) {
        val trimmedTitle = title.trim()
        val trimmedTime = time.trim()
        if (trimmedTitle.isEmpty()) {
            throw IllegalArgumentException("Task title cannot be empty")
        }
        taskRepository.addTask(trimmedTitle, trimmedTime)
    }
}
