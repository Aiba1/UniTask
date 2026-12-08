package com.example.unitask

import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository
import com.example.unitask.domain.usecase.AddTaskUseCase
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.presentation.state.UiEvent
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.viewmodel.TasksViewModel
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class TasksViewModelTest {

    private val repository = FakeRepository()

    @Before
    fun setUp() = Dispatchers.setMain(UnconfinedTestDispatcher())

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun retrySubscribesAgainAfterError() {
        repository.error = AppException(AppError.NO_NETWORK)
        val viewModel = viewModel()
        assertEquals(UiState.Error(R.string.error_no_network), viewModel.uiState.value.tasksState)

        repository.error = null
        viewModel.onRetry()

        assertEquals(UiState.Success(listOf(TASK)), viewModel.uiState.value.tasksState)
    }

    @Test
    fun deleteReportsSuccessAndFailure() = runTest {
        val viewModel = viewModel()
        viewModel.onTaskDelete(TASK.id)
        assertEquals(UiEvent.ShowMessage(R.string.message_task_deleted), viewModel.events.first())

        repository.error = AppException(AppError.PERMISSION_DENIED)
        viewModel.onTaskDelete(TASK.id)
        assertEquals(UiEvent.ShowMessage(R.string.error_permission_denied), viewModel.events.first())
    }

    @Test
    fun secondTapWhileAddingDoesNotCreateDuplicate() {
        val viewModel = viewModel()
        viewModel.onAddClick()
        viewModel.onTaskAdd("Essay", "12:00")
        viewModel.onTaskAdd("Essay", "12:00")
        assertTrue(viewModel.uiState.value.showAddDialog)

        repository.addGate.complete(Unit)

        assertEquals(1, repository.addCalls)
        assertFalse(viewModel.uiState.value.showAddDialog)
        assertFalse(viewModel.uiState.value.isAdding)
    }

    private fun viewModel() = TasksViewModel(
        GetTasksUseCase(repository),
        AddTaskUseCase(repository),
        ToggleTaskUseCase(repository),
        DeleteTaskUseCase(repository)
    )

    private companion object {
        val TASK = TaskItem("1", "Read", "12:00", false)
    }

    private class FakeRepository : TaskRepository {
        var error: Exception? = null
        var addCalls = 0
        val addGate = CompletableDeferred<Unit>()

        override fun getTasksFlow(): Flow<List<TaskItem>> = flow {
            error?.let { throw it }
            emit(listOf(TASK))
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
        ): NetworkResult<List<LibraryItem>> = NetworkResult.Success(emptyList())
    }
}
