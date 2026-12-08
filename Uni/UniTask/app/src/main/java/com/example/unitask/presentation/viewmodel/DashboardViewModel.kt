package com.example.unitask.presentation.viewmodel

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.data.local.LocationHelper
import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.usecase.GetClassesUseCase
import com.example.unitask.domain.usecase.GetNearbyLibrariesUseCase
import com.example.unitask.domain.usecase.GetRecommendedBooksUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.ObserveCurrentUserUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.presentation.state.UiState
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val studentName: String = "Student",
    val tasksState: UiState<List<TaskItem>> = UiState.Loading,
    val classesState: UiState<List<ClassItem>> = UiState.Loading,
    val booksState: UiState<List<BookDoc>> = UiState.Loading,
    val selectedBookTopic: String = "Computer Science",
    val librariesState: UiState<List<LibraryItem>> = UiState.Error("Tap 'Find Nearby Libraries 📍' to locate study spaces near you.")
) {
    val tasks: List<TaskItem>
        get() = (tasksState as? UiState.Success)?.data.orEmpty()
    val classes: List<ClassItem>
        get() = (classesState as? UiState.Success)?.data.orEmpty()
    val completedCount: Int
        get() = tasks.count { it.isCompleted }
    val totalCount: Int
        get() = tasks.size
    val progressFraction: Float
        get() = if (totalCount > 0) completedCount.toFloat() / totalCount else 0f
}

class DashboardViewModel(
    private val getTasksUseCase: GetTasksUseCase,
    private val getClassesUseCase: GetClassesUseCase,
    private val toggleTaskUseCase: ToggleTaskUseCase,
    private val getRecommendedBooksUseCase: GetRecommendedBooksUseCase,
    private val getNearbyLibrariesUseCase: GetNearbyLibrariesUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var booksJob: Job? = null

    init {
        observeUser()
        observeTasks()
        observeClasses()
        loadBooks(uiState.value.selectedBookTopic)
    }

    private fun observeUser() {
        observeCurrentUserUseCase()
            .filterNotNull()
            .onEach { user -> _uiState.update { it.copy(studentName = user.displayName) } }
            .launchIn(viewModelScope)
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

    fun onBookTopicSelected(topic: String) = loadBooks(topic)

    fun onRetryBooks() = loadBooks(_uiState.value.selectedBookTopic)

    private fun loadBooks(topic: String) {
        // A slow response for the previous topic must not overwrite the current one.
        booksJob?.cancel()
        _uiState.update { it.copy(selectedBookTopic = topic, booksState = UiState.Loading) }
        booksJob = viewModelScope.launch {
            when (val result = getRecommendedBooksUseCase(query = topic)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(booksState = UiState.Success(result.data)) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(booksState = UiState.Error(result.message)) }
                }
            }
        }
    }

    fun onFetchLibraries(context: Context) {
        if (uiState.value.librariesState is UiState.Loading) return
        _uiState.update { it.copy(librariesState = UiState.Loading) }
        viewModelScope.launch {
            val locationHelper = LocationHelper(context)
            val location = locationHelper.getCurrentLocation()

            if (location == null) {
                _uiState.update {
                    it.copy(librariesState = UiState.Error("Location is turned off on your device. Please turn on Location in settings and tap Retry."))
                }
                return@launch
            }

            when (val result = getNearbyLibrariesUseCase(location.latitude, location.longitude)) {
                is NetworkResult.Success -> {
                    _uiState.update { it.copy(librariesState = UiState.Success(result.data)) }
                }
                is NetworkResult.Error -> {
                    _uiState.update { it.copy(librariesState = UiState.Error(result.message)) }
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        _uiState.update {
            it.copy(librariesState = UiState.Error("Location permission denied. Please allow location access to find nearby libraries."))
        }
    }

    fun onTaskToggle(taskId: String, currentCompletedState: Boolean) {
        viewModelScope.launch {
            try {
                toggleTaskUseCase(taskId, currentCompletedState)
            } catch (_: Exception) {}
        }
    }
}
