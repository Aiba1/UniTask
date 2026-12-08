package com.example.unitask.domain.repository

import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getTasksFlow(): Flow<List<TaskItem>>
    fun getClassesFlow(): Flow<List<ClassItem>>
    suspend fun getTaskById(taskId: String): TaskItem?
    suspend fun addTask(title: String, time: String)
    suspend fun updateTask(taskId: String, title: String, time: String)
    suspend fun toggleTask(taskId: String, currentCompletedState: Boolean)
    suspend fun deleteTask(taskId: String)
    suspend fun addClass(title: String, time: String, room: String, day: String)
    suspend fun deleteClass(classId: String)
    suspend fun fetchRecommendedBooks(query: String = "computer science"): NetworkResult<List<BookDoc>>
    suspend fun fetchNearbyLibraries(latitude: Double, longitude: Double): NetworkResult<List<LibraryItem>>
}
