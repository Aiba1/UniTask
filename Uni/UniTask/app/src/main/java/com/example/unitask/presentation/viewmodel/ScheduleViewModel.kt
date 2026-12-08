package com.example.unitask.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.usecase.AddClassUseCase
import com.example.unitask.domain.usecase.DeleteClassUseCase
import com.example.unitask.domain.usecase.GetClassesUseCase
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

data class ScheduleUiState(
    val classesState: UiState<List<ClassItem>> = UiState.Loading,
    val showAddDialog: Boolean = false,
    val errorMessage: String? = null
)

class ScheduleViewModel(
    private val getClassesUseCase: GetClassesUseCase,
    private val addClassUseCase: AddClassUseCase,
    private val deleteClassUseCase: DeleteClassUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScheduleUiState())
    val uiState: StateFlow<ScheduleUiState> = _uiState.asStateFlow()

    init {
        observeClasses()
    }

    private fun observeClasses() {
        getClassesUseCase()
            .onEach { classes ->
                _uiState.update { it.copy(classesState = UiState.Success(classes)) }
            }
            .catch { e ->
                _uiState.update { it.copy(classesState = UiState.Error(e.localizedMessage ?: "Failed to load classes")) }
            }
            .launchIn(viewModelScope)
    }

    fun onAddClick() {
        _uiState.update { it.copy(showAddDialog = true) }
    }

    fun onDismissDialog() {
        _uiState.update { it.copy(showAddDialog = false) }
    }

    fun onClassAdd(title: String, time: String, room: String, day: String) {
        viewModelScope.launch {
            try {
                addClassUseCase(title, time, room, day)
                _uiState.update { it.copy(showAddDialog = false) }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to add class") }
            }
        }
    }

    fun onClassDelete(classId: String) {
        viewModelScope.launch {
            try {
                deleteClassUseCase(classId)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.localizedMessage ?: "Failed to delete class") }
            }
        }
    }
}
