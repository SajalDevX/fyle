package app.fyle.ai.ui.home

import android.os.Environment
import android.os.StatFs
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fyle.ai.data.repository.StorageRepository
import app.fyle.ai.domain.model.StorageVolume
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class HomeViewModel(
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState = _uiState.asStateFlow()

    init {
        observeStorage()
    }

    private fun observeStorage() {
        storageRepository.observeVolumes()
            .onEach { volumes ->
                _uiState.update { it.copy(storageVolumes = volumes, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun onEvent(event: HomeUiEvent) {
        when (event) {
            HomeUiEvent.Refresh -> { /* Repository flow handles this or we can force refresh if needed */ }
            is HomeUiEvent.CategoryClick -> { /* Navigate to Category */ }
            is HomeUiEvent.StorageClick -> { /* Navigate to Browser */ }
        }
    }
}
