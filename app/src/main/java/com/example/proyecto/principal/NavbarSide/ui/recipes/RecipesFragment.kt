package com.example.proyecto.principal.NavbarSide.ui.recipes

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto.databinding.FragmentRecipesBinding
import com.example.proyecto.principal.Buttom.Novelty.NovedadesAdapter


class RecipesFragment : Fragment() {

    private val viewModel: RecipesViewModel by viewModels()

    private var _binding: FragmentRecipesBinding? = null
    private val binding get() = _binding!!

    private lateinit var recetasAdapter: NovedadesAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentRecipesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        recetasAdapter = NovedadesAdapter()
        binding.recyclerViewRecetas.apply {
            layoutManager = LinearLayoutManager(context)
            adapter = recetasAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.todasLasRecetas.observe(viewLifecycleOwner) { recetas ->
            recetasAdapter.submitList(recetas)

            binding.textViewNoRecetas.isVisible = recetas.isEmpty()
            binding.recyclerViewRecetas.isVisible = recetas.isNotEmpty()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
