package app.fyle.ai.ui.browser

import app.fyle.ai.domain.model.FileItem
import app.fyle.ai.domain.model.OperationProgress

data class BrowserUiState(
    val currentPath: String = "/",
    val files: List<FileItem> = emptyList(),
    val selection: Set<String> = emptySet(),
    val activeOperation: OperationProgress? = null,
    val isLoading: Boolean = false,
    val error: String? = null
) {
    val isSelectionMode: Boolean get() = selection.isNotEmpty()
}

sealed interface BrowserUiEvent {
    data class OpenFolder(val folder: FileItem) : BrowserUiEvent
    data class OpenFile(val file: FileItem) : BrowserUiEvent
    data class ToggleSelection(val fileId: String) : BrowserUiEvent
    data object ClearSelection : BrowserUiEvent
    data object DeleteSelected : BrowserUiEvent
    data object Refresh : BrowserUiEvent
    data object NavigateUp : BrowserUiEvent
}
