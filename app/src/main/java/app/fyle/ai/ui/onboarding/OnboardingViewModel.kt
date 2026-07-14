package app.fyle.ai.ui.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import app.fyle.ai.data.repository.OnboardingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

import app.fyle.ai.data.repository.StorageRepository

data class OnboardingUiState(
    val currentStep: Int = 0,
    val isPermissionGranted: Boolean = false,
    val isLoading: Boolean = false
)

sealed class OnboardingUiEvent {
    data object NextStep : OnboardingUiEvent()
    data class GrantStorage(val uri: android.net.Uri, val name: String) : OnboardingUiEvent()
    data object FinishOnboarding : OnboardingUiEvent()
}

class OnboardingViewModel(
    private val onboardingRepository: OnboardingRepository,
    private val storageRepository: StorageRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(OnboardingUiState())
    val uiState = _uiState.asStateFlow()

    fun handleAction(event: OnboardingUiEvent) {
        when (event) {
            OnboardingUiEvent.NextStep -> {
                _uiState.update { it.copy(currentStep = it.currentStep + 1) }
            }
            is OnboardingUiEvent.GrantStorage -> {
                viewModelScope.launch {
                    storageRepository.persistGrant(event.uri, event.name)
                }
            }
            OnboardingUiEvent.FinishOnboarding -> {
                viewModelScope.launch {
                    onboardingRepository.setOnboardingCompleted()
                }
            }
        }
    }
}
