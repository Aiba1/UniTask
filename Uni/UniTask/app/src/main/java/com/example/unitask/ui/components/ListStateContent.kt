package com.example.unitask.ui.components

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import com.example.unitask.presentation.state.UiState

/** Shows Loading, Empty or Error for [state], or [content] when there is something to list. */
@Composable
fun <T> ListStateContent(
    state: UiState<List<T>>,
    emptyIcon: ImageVector,
    emptyText: String,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (List<T>) -> Unit
) {
    when (state) {
        is UiState.Loading -> LoadingState(modifier)
        is UiState.Error -> ErrorState(stringResource(state.messageRes), onRetry, modifier)
        is UiState.Success ->
            if (state.data.isEmpty()) EmptyState(emptyIcon, emptyText, modifier) else content(state.data)
    }
}

/** [ListStateContent] for a dashboard section: the placeholders sit on a card of their own. */
@Composable
fun <T> SectionStateContent(
    state: UiState<List<T>>,
    emptyIcon: ImageVector,
    emptyText: String,
    onRetry: () -> Unit,
    content: @Composable (List<T>) -> Unit
) {
    if (state is UiState.Success && state.data.isNotEmpty()) {
        content(state.data)
    } else {
        SectionCard {
            ListStateContent(state, emptyIcon, emptyText, onRetry, Modifier.fillMaxWidth(), content)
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
