package com.example.unitask.ui.components

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.platform.LocalResources
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import com.example.unitask.presentation.state.UiEvent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.launch

/**
 * One snackbar for the whole app. It lives above the navigation graph, so "Task deleted" stays
 * visible after the details screen that reported it has closed.
 */
@Stable
class AppSnackbar(
    private val scope: CoroutineScope,
    private val resources: Resources
) {
    private val hostState = SnackbarHostState()

    fun show(@StringRes messageRes: Int) {
        // The latest message matters most; do not make it wait in a queue.
        hostState.currentSnackbarData?.dismiss()
        scope.launch { hostState.showSnackbar(resources.getString(messageRes)) }
    }

    @Composable
    fun Host() = SnackbarHost(hostState)
}

@Composable
fun rememberAppSnackbar(): AppSnackbar {
    val scope = rememberCoroutineScope()
    val resources = LocalResources.current
    return remember(scope, resources) { AppSnackbar(scope, resources) }
}

/** Handles one-shot [events] while the screen is visible; the rest wait in the channel. */
@Composable
fun UiEventEffect(
    events: Flow<UiEvent>,
    snackbar: AppSnackbar,
    onNavigateBack: () -> Unit = {}
) {
    val lifecycle = LocalLifecycleOwner.current.lifecycle
    val currentOnNavigateBack by rememberUpdatedState(onNavigateBack)

    LaunchedEffect(events, snackbar, lifecycle) {
        lifecycle.repeatOnLifecycle(Lifecycle.State.STARTED) {
            events.collect { event ->
                when (event) {
                    is UiEvent.ShowMessage -> snackbar.show(event.messageRes)
                    UiEvent.NavigateBack -> currentOnNavigateBack()
                }
            }
        }
    }
}
