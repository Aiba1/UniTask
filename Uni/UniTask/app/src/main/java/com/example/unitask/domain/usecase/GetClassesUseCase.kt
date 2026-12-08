package com.example.unitask.domain.usecase

import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow

class GetClassesUseCase(
    private val taskRepository: TaskRepository
) {
    operator fun invoke(): Flow<List<ClassItem>> = taskRepository.getClassesFlow()
}
