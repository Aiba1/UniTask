package com.example.unitask

import com.example.unitask.domain.location.GeoPoint
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf

class FakeTaskRepository(
    private val initialTasks: List<TaskItem> = emptyList()
) : TaskRepository {
    var error: Exception? = null
    var addCalls = 0
    var librariesRequestedAt: GeoPoint? = null
    val addGate = CompletableDeferred<Unit>()

    override fun getTasksFlow(): Flow<List<TaskItem>> = flow {
        error?.let { throw it }
        emit(initialTasks)
    }
    override fun getClassesFlow(): Flow<List<ClassItem>> = flowOf(emptyList())
    override suspend fun getTaskById(taskId: String): TaskItem? = null
    override suspend fun addTask(title: String, time: String) {
        addCalls++
        addGate.await()
    }
    override suspend fun updateTask(taskId: String, title: String, time: String) = Unit
    override suspend fun toggleTask(taskId: String, currentCompletedState: Boolean) = Unit
    override suspend fun deleteTask(taskId: String) {
        error?.let { throw it }
    }
    override suspend fun addClass(title: String, time: String, room: String, day: String) = Unit
    override suspend fun deleteClass(classId: String) = Unit
    override suspend fun fetchNearbyLibraries(
        latitude: Double,
        longitude: Double
    ): NetworkResult<List<LibraryItem>> {
        librariesRequestedAt = GeoPoint(latitude, longitude)
        return NetworkResult.Success(emptyList())
    }
}
