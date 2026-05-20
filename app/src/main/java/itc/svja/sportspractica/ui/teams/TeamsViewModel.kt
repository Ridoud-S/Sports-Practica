package itc.svja.sportspractica.ui.teams

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import itc.svja.sportspractica.data.model.SportElement
import itc.svja.sportspractica.data.repository.SportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class TeamsViewModel(
    private val repository: SportsRepository = SportsRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow<TeamsUiState>(TeamsUiState.Loading)
    val uiState: StateFlow<TeamsUiState> = _uiState.asStateFlow()

    init {
        fetchTeams()
    }

    fun fetchTeams() {
        viewModelScope.launch {
            _uiState.value = TeamsUiState.Loading
            repository.getTeams("Spanish La Liga")
                .onSuccess { items ->
                    _uiState.value = TeamsUiState.Success(items)
                }
                .onFailure { error ->
                    _uiState.value = TeamsUiState.Error(
                        error.message ?: "Error al cargar los equipos."
                    )
                }
        }
    }
}

sealed class TeamsUiState {
    object Loading : TeamsUiState()
    data class Success(val items: List<SportElement>) : TeamsUiState()
    data class Error(val message: String) : TeamsUiState()
}
