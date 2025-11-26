package com.example.proyecto.principal.NavbarSide.ui.perfil.Principal

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.example.proyecto.data.Receta
import com.example.proyecto.databinding.FragmentPerfilPrincipalBinding
import kotlinx.coroutines.launch

class Perfil_PrincipalFragment : Fragment() {

    private val viewModel: PerfilPrincipalViewModel by viewModels()

    private var _binding: FragmentPerfilPrincipalBinding? = null
    private val binding get() = _binding!!

    private lateinit var recetasAdapter: RecetasUsuarioAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilPrincipalBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupRecyclerView() {
        recetasAdapter = RecetasUsuarioAdapter()
        recetasAdapter.onItemLongClickListener = {
            mostrarDialogoDeConfirmacion(it)
        }

        binding.recyclerViewRecetas.apply {
            layoutManager = GridLayoutManager(context, 2)
            adapter = recetasAdapter
        }
    }

    private fun observeViewModel() {
        viewModel.recetasDelUsuario.observe(viewLifecycleOwner) { recetas ->
            recetasAdapter.submitList(recetas)
            binding.textViewNoRecetas.isVisible = recetas.isEmpty()
            binding.recyclerViewRecetas.isVisible = recetas.isNotEmpty()
        }
    }

    private fun mostrarDialogoDeConfirmacion(receta: Receta) {
        AlertDialog.Builder(requireContext())
            .setTitle("Confirmar eliminación")
            .setMessage("¿Estás seguro de que quieres eliminar la receta '${receta.titulo}'?")
            .setPositiveButton("Eliminar") { dialog, _ ->
                viewLifecycleOwner.lifecycleScope.launch {
                    viewModel.eliminarReceta(receta)
                }
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar") { dialog, _ ->
                dialog.dismiss()
            }
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
