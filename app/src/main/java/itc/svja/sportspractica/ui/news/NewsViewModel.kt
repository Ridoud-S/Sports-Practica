package itc.svja.sportspractica.ui.news

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import itc.svja.sportspractica.data.model.SportElement
import itc.svja.sportspractica.data.repository.SportsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel for the News screen.
 *
 * Exposes a [StateFlow] of [NewsUiState] so the Fragment only observes
 * a single, immutable stream — no direct coupling to the repository.
 *
 * The repository is injected via the constructor to keep this class
 * testable without hitting the real network.
 */
class NewsViewModel(
    private val repository: SportsRepository = SportsRepository()
) : ViewModel() {

    /** Internal mutable state; only this class can write to it. */
    private val _uiState = MutableStateFlow<NewsUiState>(NewsUiState.Loading)

    /**
     * Public, read-only state observed by [NewsFragment].
     * Starts as [NewsUiState.Loading] so the Fragment shows a spinner
     * immediately while data is being fetched.
     */
    val uiState: StateFlow<NewsUiState> = _uiState.asStateFlow()

    init {
        fetchNews()
    }

    /** Triggers a network call. Can be invoked again for pull-to-refresh. */
    fun fetchNews() {
        viewModelScope.launch {
            _uiState.value = NewsUiState.Loading

            repository.getNews()
                .onSuccess { items ->
                    _uiState.value = NewsUiState.Success(items)
                }
                .onFailure { error ->
                    _uiState.value = NewsUiState.Error(
                        error.message ?: "Error desconocido al cargar las noticias."
                    )
                }
        }
    }
}

/**
 * Sealed hierarchy that models every possible state of the News screen.
 *
 * Using a sealed class (instead of nullable LiveData fields) makes
 * exhaustive `when` expressions mandatory, preventing forgotten states.
 */
sealed class NewsUiState {

    /** Data is being loaded from the network. Show a progress indicator. */
    object Loading : NewsUiState()

    /**
     * Data loaded successfully.
     * @param items Non-empty list of [SportElement] ready to display.
     */
    data class Success(val items: List<SportElement>) : NewsUiState()

    /**
     * An error occurred (network, HTTP, or parsing).
     * @param message Human-readable reason to show in a Snackbar / TextView.
     */
    data class Error(val message: String) : NewsUiState()
}
