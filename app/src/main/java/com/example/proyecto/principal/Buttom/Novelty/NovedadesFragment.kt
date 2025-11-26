package com.example.proyecto.principal.Buttom.Novelty

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto.data.Receta // SOLUCIÓN: Importar la clase compartida correcta
import com.example.proyecto.databinding.FragmentNovedadesBinding
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class NovedadesFragment : Fragment() {

    private var _binding: FragmentNovedadesBinding? = null
    private val binding get() = _binding!!

    private lateinit var adapter: NovedadesAdapter
    private lateinit var database: FirebaseDatabase
    private var recetasListener: ValueEventListener? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentNovedadesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        database = FirebaseDatabase.getInstance()
        setupRecyclerView()
        escucharNovedadesDeFirebase()
    }

    private fun setupRecyclerView() {
        adapter = NovedadesAdapter()
        binding.recyclerViewNovedades.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerViewNovedades.adapter = adapter
    }

    private fun escucharNovedadesDeFirebase() {
        binding.progressBar.visibility = View.VISIBLE // Mostrar ProgressBar
        val recetasRef = database.getReference("recetas")

        recetasListener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val listaRecetas = mutableListOf<Receta>()
                snapshot.children.forEach { data ->
                    val receta = data.getValue(Receta::class.java)
                    receta?.let { listaRecetas.add(it) }
                }
                
                listaRecetas.sortByDescending { it.fechaPublicacion }

                adapter.submitList(listaRecetas)
                binding.progressBar.visibility = View.GONE // Ocultar ProgressBar


                binding.recyclerViewNovedades.isVisible = listaRecetas.isNotEmpty()
                binding.textViewNoNovedades.isVisible = listaRecetas.isEmpty()
            }

            override fun onCancelled(error: DatabaseError) {
                binding.progressBar.visibility = View.GONE // Ocultar ProgressBar
                // Opcional: Mostrar un mensaje de error
                binding.textViewNoNovedades.text = "Error al cargar las recetas"
                binding.textViewNoNovedades.isVisible = true
            }
        }

        recetasRef.addValueEventListener(recetasListener!!)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
        recetasListener?.let {
            database.getReference("recetas").removeEventListener(it)
        }
    }

    companion object {
        fun newInstance() = NovedadesFragment()
    }
}
