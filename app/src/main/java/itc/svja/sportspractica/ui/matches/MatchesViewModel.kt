package itc.svja.sportspractica.ui.matches

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import itc.svja.sportspractica.data.model.SportElement
import itc.svja.sportspractica.data.repository.SportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class MatchesViewModel(
    private val repository: SportsRepository = SportsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<MatchesUiState>(MatchesUiState.Loading)
    val uiState: StateFlow<MatchesUiState> = _uiState.asStateFlow()

    init {
        fetchMatches()
    }

    fun fetchMatches() {
        viewModelScope.launch {
            _uiState.value = MatchesUiState.Loading
            repository.getMatches()
                .onSuccess { items ->
                    _uiState.value = MatchesUiState.Success(items)
                }
                .onFailure { error ->
                    _uiState.value = MatchesUiState.Error(
                        error.message ?: "Error al cargar los encuentros."
                    )
                }
        }
    }
}

sealed class MatchesUiState {
    object Loading : MatchesUiState()
    data class Success(val items: List<SportElement>) : MatchesUiState()
    data class Error(val message: String) : MatchesUiState()
}
