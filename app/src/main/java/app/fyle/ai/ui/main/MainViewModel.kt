package app.fyle.ai.ui.main

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fyle.ai.data.repository.MainRepository
import app.fyle.ai.ui.state.MainUiEvent
import app.fyle.ai.ui.state.MainUiState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Drives the Main screen using an unidirectional data flow:
 * UI -> `onEvent` -> ViewModel -> `uiState` / `_uiEvents` -> UI.
 *
 * - State uses `StateFlow` so the latest snapshot is always replayable to new collectors.
 * - Events use `SharedFlow` so one-shot signals (toast, navigate) aren't re-delivered
 *   on rotation.
 */
class MainViewModel(
    private val repository: MainRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<MainUiEvent>(extraBufferCapacity = 8)
    val uiEvents = _uiEvents.asSharedFlow()

    init {
        // Confirm DI wiring on startup so a misconfigured graph fails loudly.
        viewModelScope.launch {
            _uiState.update { it.copy(message = repository.ping()) }
        }
    }

    /** Single entry point used by the Composable to dispatch user actions. */
    fun onEvent(event: MainUiEvent) {
        when (event) {
            is MainUiEvent.ShowToast -> emit(event)
            MainUiEvent.NavigateToSettings -> emit(event)
        }
    }

    private fun emit(event: MainUiEvent) {
        viewModelScope.launch { _uiEvents.emit(event) }
    }
}
