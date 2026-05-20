package itc.svja.sportspractica.ui.favorites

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
import itc.svja.sportspractica.databinding.FragmentFavoritesBinding
import itc.svja.sportspractica.ui.adapters.SportElementAdapter
import itc.svja.sportspractica.ui.auth.LoginActivity
import itc.svja.sportspractica.ui.detail.DetailActivity
import kotlinx.coroutines.launch

class FavoritesFragment : Fragment() {

    private var _binding: FragmentFavoritesBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoritesViewModel by viewModels()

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
        _binding = FragmentFavoritesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeUiState()
        setupListeners()
    }

    override fun onResume() {
        super.onResume()
        viewModel.fetchFavorites()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        binding.rvFavorites.adapter = null
        _binding = null
    }

    private fun setupRecyclerView() {
        binding.rvFavorites.apply {
            adapter = this@FavoritesFragment.adapter
            layoutManager = LinearLayoutManager(requireContext())
            setHasFixedSize(true)
        }
    }

    private fun setupListeners() {
        binding.btnIrALogin.setOnClickListener {
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            activity?.finish()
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

    private fun renderState(state: FavoritesUiState) {
        binding.progressBar.isVisible = false
        binding.rvFavorites.isVisible = false
        binding.layoutVacio.isVisible = false
        binding.layoutInvitado.isVisible = false

        when (state) {
            is FavoritesUiState.Loading -> {
                binding.progressBar.isVisible = true
            }
            is FavoritesUiState.GuestMode -> {
                binding.layoutInvitado.isVisible = true
            }
            is FavoritesUiState.Success -> {
                if (state.items.isEmpty()) {
                    binding.layoutVacio.isVisible = true
                } else {
                    binding.rvFavorites.isVisible = true
                    adapter.submitList(state.items)
                }
            }
        }
    }
}