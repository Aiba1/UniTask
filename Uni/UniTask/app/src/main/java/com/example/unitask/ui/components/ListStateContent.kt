package com.example.unitask.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.unitask.presentation.state.UiState

/**
 * Full-screen list: shows Loading, Empty or Error for [state], or [content] when there is something
 * to list. [modifier] has to limit the height, because the placeholders scroll on low screens.
 */
@Composable
fun <T> ListStateContent(
    state: UiState<List<T>>,
    emptyIcon: ImageVector,
    emptyText: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (List<T>) -> Unit
) {
    AnimatedListState(state, modifier, content) { placeholderState ->
        StatePlaceholder(
            state = placeholderState,
            emptyIcon = emptyIcon,
            emptyText = emptyText,
            onRetry = onRetry,
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        )
    }
}

/** The same for a dashboard section: the placeholders sit on a card and take only the space they need. */
@Composable
fun <T> SectionStateContent(
    state: UiState<List<T>>,
    emptyIcon: ImageVector,
    emptyText: String,
    onRetry: () -> Unit,
    content: @Composable (List<T>) -> Unit
) {
    AnimatedListState(state, Modifier.fillMaxWidth(), content) { placeholderState ->
        SectionCard {
            StatePlaceholder(placeholderState, emptyIcon, emptyText, onRetry, Modifier.fillMaxWidth())
        }
    }
}

@Composable
fun SectionCard(content: @Composable () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.large,
        color = MaterialTheme.colorScheme.surface,
        content = content
    )
}

private enum class StateKind { LOADING, ERROR, EMPTY, CONTENT }

private val UiState<List<*>>.kind: StateKind
    get() = when (this) {
        is UiState.Loading -> StateKind.LOADING
        is UiState.Error -> StateKind.ERROR
        is UiState.Success -> if (data.isEmpty()) StateKind.EMPTY else StateKind.CONTENT
    }

/** Cross-fades between kinds of state, but not on every change of the list itself. */
@Composable
private fun <T> AnimatedListState(
    state: UiState<List<T>>,
    modifier: Modifier,
    content: @Composable (List<T>) -> Unit,
    placeholder: @Composable (UiState<List<T>>) -> Unit
) {
    AnimatedContent(
        targetState = state,
        modifier = modifier,
        transitionSpec = { fadeIn() togetherWith fadeOut() },
        contentKey = { it.kind },
        label = "listState"
    ) { shownState ->
        if (shownState is UiState.Success && shownState.data.isNotEmpty()) {
            content(shownState.data)
        } else {
            placeholder(shownState)
        }
    }
}

@Composable
private fun StatePlaceholder(
    state: UiState<List<*>>,
    emptyIcon: ImageVector,
    emptyText: String,
    onRetry: () -> Unit,
    modifier: Modifier
) {
    when (state) {
        is UiState.Loading -> LoadingState(modifier)
        is UiState.Error -> ErrorState(stringResource(state.messageRes), onRetry, modifier)
        is UiState.Success -> EmptyState(emptyIcon, emptyText, modifier)
    }
}
