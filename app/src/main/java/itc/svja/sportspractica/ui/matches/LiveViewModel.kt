package itc.svja.sportspractica.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import itc.svja.sportspractica.data.model.SportElement
import itc.svja.sportspractica.data.repository.SportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class LiveViewModel(
    private val repository: SportsRepository = SportsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<LiveUiState>(LiveUiState.Loading)
    val uiState: StateFlow<LiveUiState> = _uiState.asStateFlow()

    init {
        fetchLiveEvents()
    }

    fun fetchLiveEvents() {
        viewModelScope.launch {
            _uiState.value = LiveUiState.Loading
            repository.getLiveEvents()
                .onSuccess { items ->
                    _uiState.value = LiveUiState.Success(items)
                }
                .onFailure { error ->
                    _uiState.value = LiveUiState.Error(
                        error.message ?: "Error al cargar los eventos en vivo."
                    )
                }
        }
    }
}

sealed class LiveUiState {
    object Loading : LiveUiState()
    data class Success(val items: List<SportElement>) : LiveUiState()
    data class Error(val message: String) : LiveUiState()
}
