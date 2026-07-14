package app.fyle.ai.ui.browser

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fyle.ai.data.repository.FileOperationRepository
import app.fyle.ai.data.repository.FileRepository
import app.fyle.ai.domain.model.FileOperation
import app.fyle.ai.domain.model.OperationProgress
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import androidx.core.net.toUri

class BrowserViewModel(
    private val fileRepository: FileRepository,
    private val operationRepository: FileOperationRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(BrowserUiState())
    val uiState = _uiState.asStateFlow()

    fun loadDirectory(uriString: String?) {
        if (uriString == null) {
            _uiState.update { it.copy(error = "Invalid path", isLoading = false) }
            return
        }
        
        val uri = uriString.toUri()
        _uiState.update { it.copy(isLoading = true, currentPath = uriString, selection = emptySet()) }
        viewModelScope.launch {
            try {
                val files = fileRepository.listDirectory(uri)
                _uiState.update { it.copy(files = files, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
        }
    }

    fun onEvent(event: BrowserUiEvent) {
        when (event) {
            is BrowserUiEvent.OpenFile -> { /* Handle file open */ }
            is BrowserUiEvent.OpenFolder -> { /* Trigger navigation in UI */ }
            BrowserUiEvent.NavigateUp -> { /* Trigger navigation in UI */ }
            BrowserUiEvent.Refresh -> {
                loadDirectory(_uiState.value.currentPath)
            }
            is BrowserUiEvent.ToggleSelection -> {
                _uiState.update { state ->
                    val newSelection = state.selection.toMutableSet()
                    if (newSelection.contains(event.fileId)) {
                        newSelection.remove(event.fileId)
                    } else {
                        newSelection.add(event.fileId)
                    }
                    state.copy(selection = newSelection)
                }
            }
            BrowserUiEvent.ClearSelection -> {
                _uiState.update { it.copy(selection = emptySet()) }
            }
            BrowserUiEvent.DeleteSelected -> {
                val sources = _uiState.value.selection.map { it.toUri() }
                if (sources.isNotEmpty()) {
                    val operation = FileOperation.Delete(sources = sources)
                    val id = operationRepository.enqueue(operation)
                    observeOperation(id)
                    _uiState.update { it.copy(selection = emptySet()) }
                }
            }
        }
    }

    private fun observeOperation(id: String) {
        operationRepository.observeOperation(id)
            .onEach { progress ->
                _uiState.update { it.copy(activeOperation = progress) }
                if (progress?.status?.name == "SUCCEEDED" || progress?.status?.name == "FAILED") {
                    loadDirectory(_uiState.value.currentPath)
                }
            }
            .launchIn(viewModelScope)
    }
}
