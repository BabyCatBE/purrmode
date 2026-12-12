package com.babycatbe.purrmode.playback

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

/**
 * In-process view of what the single player is doing, so the interface can show the current state
 * without starting the service itself. The service is the only writer.
 */
object PlaybackStatus {

    data class State(
        val actionId: String? = null,
        val actionName: String? = null,
        val playing: Boolean = false,
        val error: String? = null,
    )

    private val _state = MutableStateFlow(State())
    val state: StateFlow<State> = _state

    fun playing(id: String, name: String) {
        _state.value = State(actionId = id, actionName = name, playing = true)
    }

    fun stopped() {
        _state.value = State()
    }

    fun failed(id: String?, name: String?, message: String) {
        _state.value = State(actionId = id, actionName = name, playing = false, error = message)
    }

    fun clearError() {
        if (_state.value.error != null) _state.value = _state.value.copy(error = null)
    }
}
