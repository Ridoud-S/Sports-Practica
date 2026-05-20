package itc.svja.sportspractica.ui.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import itc.svja.sportspractica.data.firebase.FirebaseManager
import itc.svja.sportspractica.data.model.SportElement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel : ViewModel() {

    private val _uiState = MutableStateFlow<FavoritesUiState>(FavoritesUiState.Loading)
    val uiState: StateFlow<FavoritesUiState> = _uiState.asStateFlow()

    fun fetchFavorites() {
        if (!FirebaseManager.isUserAuthenticated) {
            _uiState.value = FavoritesUiState.GuestMode
            return
        }

        viewModelScope.launch {
            _uiState.value = FavoritesUiState.Loading
            val items = FirebaseManager.getFavorites()
            _uiState.value = FavoritesUiState.Success(items)
        }
    }
}

sealed class FavoritesUiState {
    object Loading : FavoritesUiState()
    object GuestMode : FavoritesUiState()
    data class Success(val items: List<SportElement>) : FavoritesUiState()
}
