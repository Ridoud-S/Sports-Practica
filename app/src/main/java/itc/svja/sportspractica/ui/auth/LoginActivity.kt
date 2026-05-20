package itc.svja.sportspractica.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.google.android.material.snackbar.Snackbar
import itc.svja.sportspractica.ui.home.MainActivity
import itc.svja.sportspractica.data.firebase.FirebaseManager
import itc.svja.sportspractica.databinding.ActivityLoginBinding
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: AuthViewModel by viewModels()

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Si el usuario ya tiene sesión activa, ir directo a MainActivity
        if (FirebaseManager.isUserAuthenticated) {
            navigateToMain()
            return
        }

        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeAuthState()
    }

    // ─── Listeners ────────────────────────────────────────────────────────────

    private fun setupListeners() {
        with(binding) {
            btnLogin.setOnClickListener {
                viewModel.login(
                    email = etEmail.text.toString(),
                    password = etPassword.text.toString()
                )
            }

            btnRegister.setOnClickListener {
                viewModel.register(
                    email = etEmail.text.toString(),
                    password = etPassword.text.toString()
                )
            }

            tvGuest.setOnClickListener {
                navigateToMain()
            }
        }
    }

    // ─── Observar estado ──────────────────────────────────────────────────────

    private fun observeAuthState() {
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.authState.collect { state ->
                    when (state) {
                        is AuthState.Idle -> setLoadingVisible(false)

                        is AuthState.Loading -> setLoadingVisible(true)

                        is AuthState.Success -> {
                            setLoadingVisible(false)
                            navigateToMain()
                        }

                        is AuthState.Error -> {
                            setLoadingVisible(false)
                            showError(state.message)
                            viewModel.resetState()
                        }
                    }
                }
            }
        }
    }

    // ─── Helpers ──────────────────────────────────────────────────────────────

    private fun setLoadingVisible(visible: Boolean) {
        with(binding) {
            progressBar.visibility = if (visible) View.VISIBLE else View.GONE
            btnLogin.isEnabled = !visible
            btnRegister.isEnabled = !visible
            tvGuest.isEnabled = !visible
        }
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    private fun navigateToMain() {
        startActivity(Intent(this, MainActivity::class.java))
        finish()
    }
}