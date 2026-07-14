package app.fyle.ai.ui.browser

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import app.fyle.ai.domain.model.FileItem
import app.fyle.ai.ui.browser.components.BrowserTopBar
import app.fyle.ai.ui.browser.components.EmptyState
import app.fyle.ai.ui.browser.components.FileListItem
import app.fyle.ai.ui.browser.components.OperationProgressFooter
import app.fyle.ai.ui.browser.components.SelectionTopBar
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowserScreen(
    treeUri: String?,
    onNavigateBack: () -> Unit,
    onFolderClick: (FileItem) -> Unit,
    onFileClick: (FileItem) -> Unit,
    viewModel: BrowserViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(treeUri) {
        viewModel.loadDirectory(treeUri)
    }

    BackHandler(enabled = state.isSelectionMode) {
        viewModel.onEvent(BrowserUiEvent.ClearSelection)
    }

    Scaffold(
        topBar = {
            if (state.isSelectionMode) {
                SelectionTopBar(
                    selectedCount = state.selection.size,
                    onClear = { viewModel.onEvent(BrowserUiEvent.ClearSelection) },
                    onDelete = { viewModel.onEvent(BrowserUiEvent.DeleteSelected) }
                )
            } else {
                BrowserTopBar(
                    title = state.currentPath.split("/").lastOrNull() ?: "Browser",
                    onBack = onNavigateBack
                )
            }
        },
        bottomBar = {
            state.activeOperation?.let { progress ->
                OperationProgressFooter(progress = progress)
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            if (state.files.isEmpty() && !state.isLoading) {
                item {
                    EmptyState(error = state.error)
                }
            }
            
            items(state.files, key = { it.id }) { file ->
                val isSelected = state.selection.contains(file.id)
                FileListItem(
                    file = file,
                    isSelected = isSelected,
                    isInSelectionMode = state.isSelectionMode,
                    onClick = {
                        if (state.isSelectionMode) {
                            viewModel.onEvent(BrowserUiEvent.ToggleSelection(file.id))
                        } else {
                            if (file.isDirectory) onFolderClick(file) else onFileClick(file)
                        }
                    },
                    onLongClick = {
                        if (!state.isSelectionMode) {
                            viewModel.onEvent(BrowserUiEvent.ToggleSelection(file.id))
                        }
                    }
                )
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
            }
        }
    }
}
