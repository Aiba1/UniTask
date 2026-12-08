package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetTaskByIdUseCase
import com.example.unitask.domain.usecase.UpdateTaskUseCase
import com.example.unitask.ui.navigation.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskDetailUiState(
    val title: String = "",
    val time: String = "",
    val isLoading: Boolean = true,
    /** A save or delete is in progress. */
    val isSubmitting: Boolean = false,
    /** The task was saved or deleted and the screen should close. */
    val isFinished: Boolean = false,
    val showTimePicker: Boolean = false,
    /** The task could not be loaded, so there is nothing to edit. */
    val loadError: String? = null,
    val titleError: String? = null,
    val submitError: String? = null
) {
    val canSubmit: Boolean
        get() = !isLoading && !isSubmitting && loadError == null
}

class TaskDetailViewModel(
    savedStateHandle: SavedStateHandle,
    private val getTaskByIdUseCase: GetTaskByIdUseCase,
    private val updateTaskUseCase: UpdateTaskUseCase,
    private val deleteTaskUseCase: DeleteTaskUseCase
) : ViewModel() {

    private val taskId: String = savedStateHandle[Screen.TaskDetail.ARG_TASK_ID] ?: ""

    private val _uiState = MutableStateFlow(TaskDetailUiState())
    val uiState: StateFlow<TaskDetailUiState> = _uiState.asStateFlow()

    init {
        loadTask()
    }

    fun onRetry() = loadTask()

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, titleError = null, submitError = null) }
    }

    fun onTimeClick() {
        _uiState.update { it.copy(showTimePicker = true) }
    }

    fun onTimeSelected(newTime: String) {
        _uiState.update { it.copy(time = newTime, showTimePicker = false, submitError = null) }
    }

    fun onDismissTimePicker() {
        _uiState.update { it.copy(showTimePicker = false) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        submit(fallbackError = "Failed to update task") {
            updateTaskUseCase(taskId, state.title, state.time)
        }
    }

    fun onDeleteClick() {
        submit(fallbackError = "Failed to delete task") { deleteTaskUseCase(taskId) }
    }

    private fun loadTask() {
        _uiState.update { it.copy(isLoading = true, loadError = null) }
        viewModelScope.launch {
            try {
                val task = getTaskByIdUseCase(taskId)
                _uiState.update {
                    if (task == null) {
                        it.copy(isLoading = false, loadError = "Task not found")
                    } else {
                        it.copy(isLoading = false, title = task.title, time = task.time)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isLoading = false, loadError = e.localizedMessage ?: "Failed to load task")
                }
            }
        }
    }

    private fun submit(fallbackError: String, action: suspend () -> Unit) {
        if (!_uiState.value.canSubmit) return
        _uiState.update { it.copy(isSubmitting = true, titleError = null, submitError = null) }
        viewModelScope.launch {
            try {
                action()
                _uiState.update { it.copy(isSubmitting = false, isFinished = true) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: IllegalArgumentException) {
                // Thrown by UpdateTaskUseCase when the title is blank.
                _uiState.update { it.copy(isSubmitting = false, titleError = e.message ?: fallbackError) }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(isSubmitting = false, submitError = e.localizedMessage ?: fallbackError)
                }
            }
        }
    }
}
