package com.example.proyecto.principal.NavbarSide.ui.perfil.Favoritos

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.GridLayoutManager
import com.example.proyecto.databinding.FragmentPerfilFavoritosBinding
import com.example.proyecto.principal.NavbarSide.ui.perfil.Principal.RecetasUsuarioAdapter

class Perfil_FavoritosFragment : Fragment() {

    private val viewModel: PerfilFavoritosViewModel by viewModels()

    private var _binding: FragmentPerfilFavoritosBinding? = null
    private val binding get() = _binding!!

    private lateinit var recetasAdapter: RecetasUsuarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilFavoritosBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        recetasAdapter = RecetasUsuarioAdapter()
        binding.recyclerViewRecetasFavoritas.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = recetasAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.recetasFavoritas.observe(viewLifecycleOwner) { recetas ->
            recetasAdapter.submitList(recetas)
            binding.textViewNoFavoritos.isVisible = recetas.isEmpty()
            binding.recyclerViewRecetasFavoritas.isVisible = recetas.isNotEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
