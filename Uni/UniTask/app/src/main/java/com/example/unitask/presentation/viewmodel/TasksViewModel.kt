package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.R
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.usecase.AddTaskUseCase
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.presentation.state.UiEvent
import com.example.unitask.presentation.state.UiState
import com.example.unitask.presentation.state.flatMapToUiState
import com.example.unitask.presentation.state.launchWithMessages
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update

data class TasksUiState(
    val tasksState: UiState<List<TaskItem>> = UiState.Loading,
    val showAddDialog: Boolean = false,
    val isAdding: Boolean = false
)

class TasksViewModel(
    private val getTasksUseCase: GetTasksUseCase,
    private val addTaskUseCase: AddTaskUseCase,
    private val toggleTaskUseCase: ToggleTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(TasksUiState())
    val uiState: StateFlow<TasksUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private val retryTrigger = MutableStateFlow(0)

    init {
        retryTrigger
            .flatMapToUiState { getTasksUseCase() }
            .onEach { tasksState -> _uiState.update { it.copy(tasksState = tasksState) } }
            .launchIn(viewModelScope)
    }

    fun onRetry() {
        retryTrigger.update { it + 1 }
    }

    fun onAddClick() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
    }

    fun onTaskAdd(title: String, time: String) {
        // A second tap while the first one is being saved would create a duplicate.
        if (_uiState.value.isAdding) return
        _uiState.update { it.copy(isAdding = true) }
        viewModelScope.launchWithMessages(_events, successRes = R.string.message_task_added) {
            try {
                addTaskUseCase(title, time)
                _uiState.update { it.copy(showAddDialog = false) }
            } finally {
                _uiState.update { it.copy(isAdding = false) }
            }
        }
    }

    fun onTaskToggle(taskId: String, currentCompletedState: Boolean) {
        viewModelScope.launchWithMessages(_events) { toggleTaskUseCase(taskId, currentCompletedState) }
    }

    fun onTaskDelete(taskId: String) {
        viewModelScope.launchWithMessages(_events, successRes = R.string.message_task_deleted) {
            deleteTaskUseCase(taskId)
        }
    }
}
