package app.fyle.ai.ui.home

import app.fyle.ai.domain.model.CategoryType
import app.fyle.ai.domain.model.StorageVolume

data class HomeUiState(
    val storageVolumes: List<StorageVolume> = emptyList(),
    val categories: List<CategoryType> = CategoryType.entries,
    val isLoading: Boolean = false,
    val error: String? = null
)

sealed interface HomeUiEvent {
    data class CategoryClick(val category: CategoryType) : HomeUiEvent
    data class StorageClick(val volume: StorageVolume) : HomeUiEvent
    data object Refresh : HomeUiEvent
}
