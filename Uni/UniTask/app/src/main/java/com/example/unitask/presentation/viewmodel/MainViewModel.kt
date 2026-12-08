package com.example.unitask.presentation.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.data.local.LocationHelper
import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.repository.TaskRepository
import com.example.unitask.presentation.state.UiState
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.logEvent
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class BooksUiState {
    object Loading : BooksUiState()
    data class Success(val books: List<BookDoc>) : BooksUiState()
    data class Error(val message: String) : BooksUiState()
}

class MainViewModel(
    private val repository: TaskRepository,
    private val analytics: FirebaseAnalytics
) : ViewModel() {

    val navigationStack = mutableStateListOf("Home")
    val currentTab: String
        get() = navigationStack.lastOrNull() ?: "Home"

    val tasksState: StateFlow<UiState<List<TaskItem>>> = repository.getTasksFlow()
        .map<List<TaskItem>, UiState<List<TaskItem>>> { UiState.Success(it) }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Failed to load tasks")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    val classesState: StateFlow<UiState<List<ClassItem>>> = repository.getClassesFlow()
        .map<List<ClassItem>, UiState<List<ClassItem>>> { UiState.Success(it) }
        .catch { emit(UiState.Error(it.localizedMessage ?: "Failed to load classes")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = UiState.Loading
        )

    var booksState by mutableStateOf<BooksUiState>(BooksUiState.Loading)
        private set

    var selectedBookTopic by mutableStateOf("Computer Science")
        private set

    var librariesState by mutableStateOf<UiState<List<LibraryItem>>>(
        UiState.Error("Tap 'Find Nearby Libraries 📍' to locate study spaces near you.")
    )
        private set

    var showAddTaskDialog by mutableStateOf(false)
    var showAddClassDialog by mutableStateOf(false)

    init {
        loadBooks(selectedBookTopic)
    }

    fun logScreen(screenName: String) {
        analytics.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW) {
            param(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        }
    }

    fun loadBooks(topic: String = selectedBookTopic) {
        selectedBookTopic = topic
        booksState = BooksUiState.Loading
        viewModelScope.launch {
            when (val result = repository.fetchRecommendedBooks(query = topic)) {
                is NetworkResult.Success -> {
                    booksState = BooksUiState.Success(result.data)
                }
                is NetworkResult.Error -> {
                    booksState = BooksUiState.Error(result.message)
                }
            }
        }
    }

    fun fetchNearbyLibraries(context: Context) {
        if (librariesState is UiState.Loading) return

        librariesState = UiState.Loading
        viewModelScope.launch {
            val locationHelper = LocationHelper(context)
            val location = locationHelper.getCurrentLocation()

            if (location == null) {
                librariesState = UiState.Error("Location is turned off on your device. Please turn on Location in settings and tap Retry.")
                return@launch
            }

            when (val result = repository.fetchNearbyLibraries(location.latitude, location.longitude)) {
                is NetworkResult.Success -> {
                    librariesState = UiState.Success(result.data)
                }
                is NetworkResult.Error -> {
                    librariesState = UiState.Error(result.message)
                }
            }
        }
    }

    fun onLocationPermissionDenied() {
        librariesState = UiState.Error("Location permission denied. Please allow location access to find nearby libraries.")
    }

    fun navigateTo(tab: String) {
        if (currentTab != tab) {
            navigationStack.add(tab)
        }
    }

    fun popBackStack(): Boolean {
        return if (navigationStack.size > 1) {
            navigationStack.removeAt(navigationStack.lastIndex)
            true
        } else {
            false
        }
    }

    fun toggleTask(taskId: String, currentCompletedState: Boolean) {
        viewModelScope.launch {
            try {
                repository.toggleTask(taskId, currentCompletedState)
            } catch (_: Exception) {}
        }
    }

    fun deleteTask(taskId: String) {
        viewModelScope.launch {
            try {
                repository.deleteTask(taskId)
            } catch (_: Exception) {}
        }
    }

    fun addTask(title: String, time: String) {
        viewModelScope.launch {
            try {
                repository.addTask(title, time)
                showAddTaskDialog = false
            } catch (_: Exception) {}
        }
    }

    fun deleteClass(classId: String) {
        viewModelScope.launch {
            try {
                repository.deleteClass(classId)
            } catch (_: Exception) {}
        }
    }

    fun addClass(title: String, time: String, room: String, day: String) {
        viewModelScope.launch {
            try {
                repository.addClass(title, time, room, day)
                showAddClassDialog = false
            } catch (_: Exception) {}
        }
    }
}
