package com.example.unitask.domain.usecase

import com.example.unitask.domain.repository.TaskRepository

class DeleteClassUseCase(
    private val taskRepository: TaskRepository
) {
    suspend operator fun invoke(classId: String) {
        taskRepository.deleteClass(classId)
    }
}
