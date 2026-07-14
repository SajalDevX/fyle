package app.fyle.ai.ui.state

/**
 * One-shot UI side-effects that should not be replayed on configuration change
 * (navigation, snackbars, toasts). Collecting from a `SharedFlow` in Compose
 * keeps each emission a distinct event.
 */
sealed class MainUiEvent {
    data class ShowToast(val message: String) : MainUiEvent()
    data object NavigateToSettings : MainUiEvent()
}
