package app.fyle.ai.ui.state

/**
 * Immutable snapshot of everything the Main screen renders.
 * Marking the whole class `data` keeps `copy()` available so the ViewModel can
 * emit only the fields that changed.
 */
data class MainUiState(
    val isLoading: Boolean = false,
    val message: String = "",
    val error: String? = null,
)
