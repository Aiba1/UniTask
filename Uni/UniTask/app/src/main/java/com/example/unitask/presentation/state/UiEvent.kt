package com.example.unitask.presentation.state

import androidx.annotation.StringRes
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.SendChannel
import kotlinx.coroutines.launch

/** Something the screen has to do exactly once, unlike state, which can be rendered again. */
sealed interface UiEvent {
    data class ShowMessage(@param:StringRes val messageRes: Int) : UiEvent
    data object NavigateBack : UiEvent
}

/** Runs a user [action] and reports how it ended. [errorRes] replaces the text derived from the error. */
fun CoroutineScope.launchWithMessages(
    events: SendChannel<UiEvent>,
    @StringRes successRes: Int? = null,
    @StringRes errorRes: Int? = null,
    action: suspend () -> Unit
): Job = launch {
    try {
        action()
        successRes?.let { events.send(UiEvent.ShowMessage(it)) }
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        events.send(UiEvent.ShowMessage(errorRes ?: e.toMessageRes()))
    }
}
