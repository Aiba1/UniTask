package com.example.unitask.presentation.viewmodel

import android.content.Context
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.unitask.data.local.LocationHelper
import com.example.unitask.domain.model.BookDoc
import com.example.unitask.domain.model.ClassItem
import com.example.unitask.domain.model.LibraryItem
import com.example.unitask.domain.model.TaskItem
import com.example.unitask.domain.model.UserPreferences
import com.example.unitask.domain.repository.NetworkResult
import com.example.unitask.domain.usecase.GetClassesUseCase
import com.example.unitask.domain.usecase.GetNearbyLibrariesUseCase
import com.example.unitask.domain.usecase.GetRecommendedBooksUseCase
import com.example.unitask.domain.usecase.GetTasksUseCase
import com.example.unitask.domain.usecase.ObserveCurrentUserUseCase
import com.example.unitask.domain.usecase.ObserveUserPreferencesUseCase
import com.example.unitask.domain.usecase.RefreshBooksUseCase
import com.example.unitask.domain.usecase.SetSelectedBookTopicUseCase
import com.example.unitask.domain.usecase.ToggleTaskUseCase
import com.example.unitask.presentation.state.UiState
import java.io.IOException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DashboardUiState(
    val studentName: String = "Student",
    val tasksState: UiState<List<TaskItem>> = UiState.Loading,
    val classesState: UiState<List<ClassItem>> = UiState.Loading,
    val booksState: UiState<List<BookDoc>> = UiState.Loading,
    /** The last refresh failed and [booksState] holds books from the cache. */
    val isShowingOfflineBooks: Boolean = false,
    val selectedBookTopic: String = UserPreferences.DEFAULT.selectedBookTopic,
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
    private val refreshBooksUseCase: RefreshBooksUseCase,
    private val getNearbyLibrariesUseCase: GetNearbyLibrariesUseCase,
    private val observeCurrentUserUseCase: ObserveCurrentUserUseCase,
    private val observeUserPreferencesUseCase: ObserveUserPreferencesUseCase,
    private val setSelectedBookTopicUseCase: SetSelectedBookTopicUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(DashboardUiState())
    val uiState: StateFlow<DashboardUiState> = _uiState.asStateFlow()

    private var booksJob: Job? = null

    init {
        observeUser()
        observeTasks()
        observeClasses()
        loadSavedBookTopic()
    }

    private fun loadSavedBookTopic() {
        viewModelScope.launch {
            loadBooks(observeUserPreferencesUseCase().first().selectedBookTopic)
        }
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

    fun onBookTopicSelected(topic: String) {
        loadBooks(topic)
        viewModelScope.launch {
            try {
                setSelectedBookTopicUseCase(topic)
            } catch (e: IOException) {
                // The books are already loading; only the choice for the next launch is lost.
                Log.w(TAG, "Could not save the selected book topic", e)
            }
        }
    }

    fun onRetryBooks() = loadBooks(_uiState.value.selectedBookTopic)

    /** Shows cached books right away and refreshes them from the network in the background. */
    private fun loadBooks(topic: String) {
        // A slow response for the previous topic must not overwrite the current one.
        booksJob?.cancel()
        _uiState.update {
            val keepBooks = topic == it.selectedBookTopic && it.booksState is UiState.Success
            it.copy(
                selectedBookTopic = topic,
                booksState = if (keepBooks) it.booksState else UiState.Loading,
                isShowingOfflineBooks = false
            )
        }
        booksJob = viewModelScope.launch {
            val refreshResult = MutableStateFlow<NetworkResult<Int>?>(null)
            launch { refreshResult.value = refreshBooksUseCase(topic) }

            combine(getRecommendedBooksUseCase(topic), refreshResult, ::Pair)
                .catch { e ->
                    _uiState.update { it.copy(booksState = UiState.Error(e.localizedMessage ?: "Failed to load books")) }
                }
                .collect { (books, result) ->
                    _uiState.update {
                        it.copy(
                            booksState = booksState(books, result),
                            isShowingOfflineBooks = books.isNotEmpty() && result is NetworkResult.Error
                        )
                    }
                }
        }
    }

    private fun booksState(books: List<BookDoc>, refresh: NetworkResult<Int>?): UiState<List<BookDoc>> = when {
        books.isNotEmpty() -> UiState.Success(books)
        refresh is NetworkResult.Error -> UiState.Error(refresh.message)
        refresh is NetworkResult.Success && refresh.data == 0 -> UiState.Success(emptyList())
        // Still refreshing, or the refreshed rows have not been emitted by the database yet.
        else -> UiState.Loading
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

    private companion object {
        const val TAG = "UniTaskDashboard"
    }
}
