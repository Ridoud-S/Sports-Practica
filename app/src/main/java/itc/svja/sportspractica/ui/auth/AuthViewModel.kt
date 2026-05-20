package itc.svja.sportspractica.ui.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import itc.svja.sportspractica.data.firebase.FirebaseManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class AuthState {
    object Idle : AuthState()
    object Loading : AuthState()
    object Success : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {

    private val _authState = MutableStateFlow<AuthState>(AuthState.Idle)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    // ─── Validación ──────────────────────────────────────────────────────────

    private fun validateFields(email: String, password: String): String? {
        if (email.isBlank()) return "El correo no puede estar vacío."
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            return "Introduce un correo válido."
        }
        if (password.isBlank()) return "La contraseña no puede estar vacía."
        if (password.length < 6) return "La contraseña debe tener al menos 6 caracteres."
        return null // null = sin errores
    }

    // ─── Login ───────────────────────────────────────────────────────────────

    fun login(email: String, password: String) {
        val error = validateFields(email, password)
        if (error != null) {
            _authState.value = AuthState.Error(error)
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val success = FirebaseManager.loginUser(email.trim(), password)
            _authState.value = if (success) {
                AuthState.Success
            } else {
                AuthState.Error("Correo o contraseña incorrectos.")
            }
        }
    }

    // ─── Registro ────────────────────────────────────────────────────────────

    fun register(email: String, password: String) {
        val error = validateFields(email, password)
        if (error != null) {
            _authState.value = AuthState.Error(error)
            return
        }

        viewModelScope.launch {
            _authState.value = AuthState.Loading
            val success = FirebaseManager.registerUser(email.trim(), password)
            _authState.value = if (success) {
                AuthState.Success
            } else {
                AuthState.Error("No se pudo crear la cuenta. El correo puede estar en uso.")
            }
        }
    }

    // ─── Reset estado ────────────────────────────────────────────────────────

    fun resetState() {
        _authState.value = AuthState.Idle
    }
}