package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.usecase.AddTaskUseCase
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.presentation.state.UiState
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TasksUiState(
    val tasksState: UiState<List<TaskItem>> = UiState.Loading,
    val showAddDialog: Boolean = false,
    val errorMessage: String? = null
)

class TasksViewModel(
    private val getTasksUseCase: GetTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    private val toggleTaskUseCase: ToggleTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    init {
        observeTasks()
    }

    private fun observeTasks() {
        getTasksUseCase()
            .onEach { tasks ->
                _uiState.update { it.copy(tasksState = UiState.Success(tasks)) }
            }
            .catch { e ->
                _uiState.update { it.copy(tasksState = UiState.Error(e.localizedMessage ?: "Failed to load tasks")) }
            }
            .launchIn(viewModelScope)
    }

    fun onAddClick() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
    }

    fun onTaskAdd(title: String, time: String) {
        viewModelScope.launch {
            try {
                addTaskUseCase(title, time)
                _uiState.update { it.copy(showAddDialog = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to add task") }
            }
        }
    }

    fun onTaskToggle(taskId: String, currentCompletedState: Boolean) {
        viewModelScope.launch {
            try {
                toggleTaskUseCase(taskId, currentCompletedState)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to update task") }
            }
        }
    }

    fun onTaskDelete(taskId: String) {
        viewModelScope.launch {
            try {
                deleteTaskUseCase(taskId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to delete task") }
            }
        }
    }
}
