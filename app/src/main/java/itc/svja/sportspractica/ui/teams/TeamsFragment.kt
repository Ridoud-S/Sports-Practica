package itc.svja.sportspractica.ui.teams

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
import itc.svja.sportspractica.databinding.FragmentTeamsBinding
import itc.svja.sportspractica.ui.adapters.SportElementAdapter
import itc.svja.sportspractica.ui.detail.DetailActivity
import kotlinx.coroutines.launch

class TeamsFragment : Fragment() {

    private var _binding: FragmentTeamsBinding? = null
    private val binding get() = _binding!!

    private val viewModel: TeamsViewModel by viewModels()

    private val adapter: SportElementAdapter by lazy {
        SportElementAdapter { element ->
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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTeamsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeUiState()
        setupRetryButton()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvTeams.adapter = null
        _binding = null
    }

    private fun setupRecyclerView() {
        binding.rvTeams.apply {
            adapter = this@TeamsFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    private fun setupRetryButton() {
        binding.btnReintentar.setOnClickListener {
            viewModel.fetchTeams()
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewLifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->
                    renderState(state)
                }
            }
        }
    }

    private fun renderState(state: TeamsUiState) {
        binding.progressBar.isVisible = false
        binding.rvTeams.isVisible = false
        binding.layoutError.isVisible = false
        binding.layoutVacio.isVisible = false

        when (state) {
            is TeamsUiState.Loading -> {
                binding.progressBar.isVisible = true
            }
            is TeamsUiState.Success -> {
                if (state.items.isEmpty()) {
                    binding.layoutVacio.isVisible = true
                } else {
                    binding.rvTeams.isVisible = true
                    adapter.submitList(state.items)
                }
            }
            is TeamsUiState.Error -> {
                binding.layoutError.isVisible = true
                binding.tvError.text = state.message
                Snackbar.make(binding.root, state.message, Snackbar.LENGTH_LONG)
                    .setAction("Reintentar") { viewModel.fetchTeams() }
                    .show()
            }
        }
    }
}