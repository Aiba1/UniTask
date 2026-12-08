package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.R
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.usecase.AddClassUseCase
import com.example.unitask.domain.usecase.DeleteClassUseCase
import com.example.unitask.domain.usecase.GetClassesUseCase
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

data class ScheduleUiState(
    val classesState: UiState<List<ClassItem>> = UiState.Loading,
    val showAddDialog: Boolean = false,
    val isAdding: Boolean = false
)

class ScheduleViewModel(
    private val getClassesUseCase: GetClassesUseCase,
    private val addClassUseCase: AddClassUseCase,
    private val deleteClassUseCase: DeleteClassUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    private val _events = Channel<UiEvent>(Channel.BUFFERED)
    val events: Flow<UiEvent> = _events.receiveAsFlow()

    private val retryTrigger = MutableStateFlow(0)

    init {
        retryTrigger
            .flatMapToUiState { getClassesUseCase() }
            .onEach { classesState -> _uiState.update { it.copy(classesState = classesState) } }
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

    fun onClassAdd(title: String, time: String, room: String, day: String) {
        // A second tap while the first one is being saved would create a duplicate.
        if (_uiState.value.isAdding) return
        _uiState.update { it.copy(isAdding = true) }
        viewModelScope.launchWithMessages(_events, successRes = R.string.message_class_added) {
            try {
                addClassUseCase(title, time, room, day)
                _uiState.update { it.copy(showAddDialog = false) }
            } finally {
                _uiState.update { it.copy(isAdding = false) }
            }
        }
    }

    fun onClassDelete(classId: String) {
        viewModelScope.launchWithMessages(_events, successRes = R.string.message_class_deleted) {
            deleteClassUseCase(classId)
        }
    }
}
