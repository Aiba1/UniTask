package com.example.unitask.presentation.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.R
import com.example.unitask.domain.error.AppError
import com.example.unitask.domain.error.AppException
import com.example.unitask.domain.usecase.DeleteTaskUseCase
import com.example.unitask.domain.usecase.GetTaskByIdUseCase
import com.example.unitask.domain.usecase.UpdateTaskUseCase
import com.example.unitask.presentation.state.UiEvent
import com.example.unitask.presentation.state.launchWithMessages
import com.example.unitask.presentation.state.toMessageRes
import com.example.unitask.ui.navigation.Screen
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class TaskDetailUiState(
    val title: String = "",
    val time: String = "",
    val isLoading: Boolean = true,
    /** The task does not exist any more. */
    val isNotFound: Boolean = false,
    /** A save or delete is in progress. */
    val isSubmitting: Boolean = false,
    val showTimePicker: Boolean = false,
    /** The task could not be loaded, so there is nothing to edit. */
    @param:StringRes val loadErrorRes: Int? = null,
    @param:StringRes val titleErrorRes: Int? = null
) {
    val isTaskLoaded: Boolean
        get() = !isLoading && !isNotFound && loadErrorRes == null
    val canSubmit: Boolean
        get() = isTaskLoaded && !isSubmitting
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

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    init {
        loadTask()
    }

    fun onRetry() = loadTask()

    fun onTitleChange(newTitle: String) {
        _uiState.update { it.copy(title = newTitle, titleErrorRes = null) }
    }

    fun onTimeClick() {
        _uiState.update { it.copy(showTimePicker = true) }
    }

    fun onTimeSelected(newTime: String) {
        _uiState.update { it.copy(time = newTime, showTimePicker = false) }
    }

    fun onDismissTimePicker() {
        _uiState.update { it.copy(showTimePicker = false) }
    }

    fun onSaveClick() {
        val state = _uiState.value
        submit(successRes = R.string.message_task_updated) {
            updateTaskUseCase(taskId, state.title, state.time)
        }
    }

    fun onDeleteClick() {
        submit(successRes = R.string.message_task_deleted) { deleteTaskUseCase(taskId) }
    }

    private fun loadTask() {
        _uiState.update { it.copy(isLoading = true, loadErrorRes = null, isNotFound = false) }
        viewModelScope.launch {
            try {
                val task = getTaskByIdUseCase(taskId)
                _uiState.update {
                    if (task == null) {
                        it.copy(isLoading = false, isNotFound = true)
                    } else {
                        it.copy(isLoading = false, title = task.title, time = task.time)
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, loadErrorRes = e.toMessageRes()) }
            }
        }
    }

    private fun submit(@StringRes successRes: Int, action: suspend () -> Unit) {
        if (!_uiState.value.canSubmit) return
        _uiState.update { it.copy(isSubmitting = true, titleErrorRes = null) }
        viewModelScope.launchWithMessages(_events) {
            try {
                action()
                // Stays in the submitting state: the screen is about to close.
                _events.send(UiEvent.ShowMessage(successRes))
                _events.send(UiEvent.NavigateBack)
            } catch (e: Exception) {
                _uiState.update { it.copy(isSubmitting = false) }
                if (e is AppException && e.error == AppError.EMPTY_TITLE) {
                    _uiState.update { it.copy(titleErrorRes = e.toMessageRes()) }
                } else {
                    throw e
                }
            }
        }
    }
}
