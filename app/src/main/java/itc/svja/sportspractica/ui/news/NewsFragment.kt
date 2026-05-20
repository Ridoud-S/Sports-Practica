package itc.svja.sportspractica.ui.news

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import itc.svja.sportspractica.databinding.FragmentNewsBinding
import itc.svja.sportspractica.ui.adapters.SportElementAdapter
import itc.svja.sportspractica.ui.detail.DetailActivity
import kotlinx.coroutines.launch

/**
 * Fragmento que muestra la lista de noticias deportivas.
 *
 * Observa [NewsViewModel.uiState] a través de un [StateFlow] dentro de
 * [repeatOnLifecycle] para garantizar que la colección se pause cuando
 * el Fragment no está en primer plano (evita fugas de memoria).
 *
 * Flujo de estados:
 *   Loading → muestra [progressBar]
 *   Success → oculta [progressBar], entrega la lista al Adapter
 *   Error   → oculta [progressBar], muestra panel de error + Snackbar
 */
class NewsFragment : Fragment() {

    // ─── ViewBinding ─────────────────────────────────────────────────────────

    private var _binding: FragmentNewsBinding? = null
    /** Sólo válido entre onCreateView y onDestroyView. */
    private val binding get() = _binding!!

    // ─── ViewModel ───────────────────────────────────────────────────────────

    /**
     * [viewModels] delega la creación y retención al Activity,
     * por lo que sobrevive a rotaciones de pantalla sin recrear el Repository.
     */
    private val viewModel: NewsViewModel by viewModels()

    // ─── Adapter ─────────────────────────────────────────────────────────────

    private val adapter: SportElementAdapter by lazy {
        SportElementAdapter { element ->
            // Al pulsar una tarjeta → construir el Intent con las constantes
            // definidas en DetailActivity.companion y lanzar la actividad.
            val intent = Intent(requireContext(), DetailActivity::class.java).apply {
                putExtra(DetailActivity.EXTRA_ID,          element.id)
                putExtra(DetailActivity.EXTRA_TITULO,      element.titulo)
                putExtra(DetailActivity.EXTRA_DESCRIPCION, element.descripcion)
                putExtra(DetailActivity.EXTRA_IMAGEN_URL,  element.imagenUrl)
                putExtra(DetailActivity.EXTRA_TIPO,        element.tipo)
            }
            startActivity(intent)
        }
    }

    // ─── Lifecycle ────────────────────────────────────────────────────────────

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNewsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeUiState()
        setupRetryButton()
    }

    /** Nulifica el binding para evitar pérdidas de memoria. */
    override fun onDestroyView() {
        super.onDestroyView()
        // Desasociar el adapter antes de limpiar el binding evita que el
        // RecyclerView retenga referencias al ViewHolder tras la destrucción.
        binding.rvNoticias.adapter = null
        _binding = null
    }

    // ─── Setup ────────────────────────────────────────────────────────────────

    private fun setupRecyclerView() {
        binding.rvNoticias.apply {
            adapter            = this@NewsFragment.adapter
            layoutManager      = LinearLayoutManager(requireContext())
            setHasFixedSize(true)   // optimización: el tamaño del RV no cambia
        }
    }

    private fun setupRetryButton() {
        binding.btnReintentar.setOnClickListener {
            viewModel.fetchNews()
        }
    }

    // ─── Observación del StateFlow ────────────────────────────────────────────

    private fun observeUiState() {
        /**
         * [repeatOnLifecycle] garantiza que la colección se suspenda cuando
         * el Fragment pasa a estado STOPPED (ej. pantalla apagada o tarea en
         * segundo plano) y se reanude cuando vuelve a STARTED.
         */
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    // ─── Renderizado ─────────────────────────────────────────────────────────

    private fun renderState(state: NewsUiState) {
        // Primero ocultamos todo para partir de una pizarra limpia
        binding.progressBar.isVisible  = false
        binding.rvNoticias.isVisible   = false
        binding.layoutError.isVisible  = false
        binding.layoutVacio.isVisible  = false

        when (state) {

            is NewsUiState.Loading -> {
                binding.progressBar.isVisible = true
            }

            is NewsUiState.Success -> {
                if (state.items.isEmpty()) {
                    binding.layoutVacio.isVisible = true
                } else {
                    binding.rvNoticias.isVisible = true
                    adapter.submitList(state.items)
                }
            }

            is NewsUiState.Error -> {
                binding.layoutError.isVisible = true
                binding.tvError.text = state.message
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                    .setAction("Reintentar") { viewModel.fetchNews() }
                    .show()
            }
        }
    }
}