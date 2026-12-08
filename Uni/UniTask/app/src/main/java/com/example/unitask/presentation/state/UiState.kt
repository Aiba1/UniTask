package com.example.unitask.presentation.state

import androidx.annotation.StringRes
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<out T>(val data: T) : UiState<T>
    data class Error(@param:StringRes val messageRes: Int) : UiState<Nothing>
}

/** Subscribes to a fresh [source] each time this trigger changes, which is what Retry needs. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> Flow<Int>.flatMapToUiState(source: () -> Flow<T>): Flow<UiState<T>> = flatMapLatest {
    source()
        .map<T, UiState<T>> { UiState.Success(it) }
        .onStart { emit(UiState.Loading) }
        .catch { e -> emit(UiState.Error(e.toMessageRes())) }
}
