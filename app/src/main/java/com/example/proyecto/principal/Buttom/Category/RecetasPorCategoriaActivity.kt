package com.example.proyecto.principal.Buttom.Category

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.proyecto.data.Receta
import com.example.proyecto.databinding.ActivityRecetasPorCategoriaBinding
import com.example.proyecto.principal.NavbarSide.ui.perfil.Principal.RecetasUsuarioAdapter
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RecetasPorCategoriaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRecetasPorCategoriaBinding
    private lateinit var adapter: RecetasUsuarioAdapter

    private val categoria: String by lazy {
        intent.getStringExtra("categoria") ?: ""
    }

    private val viewModel: RecetasPorCategoriaViewModel by viewModels {
        RecetasPorCategoriaViewModelFactory(categoria)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRecetasPorCategoriaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (categoria.isEmpty()) {
            Toast.makeText(this, "Error: Categoría no especificada.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupUI()
        setupRecyclerView()
        observeViewModel()
    }

    private fun setupUI() {
        binding.textViewTitulo.text = "Recetas de $categoria"
        binding.btnRegresar.setOnClickListener { finish() }
    }

    private fun setupRecyclerView() {
        adapter = RecetasUsuarioAdapter()
        binding.recyclerViewRecetasPorCategoria.layoutManager = LinearLayoutManager(this)
        binding.recyclerViewRecetasPorCategoria.adapter = adapter
    }

    private fun observeViewModel() {
        // La activity ahora solo observa los datos que le provee el ViewModel
        viewModel.recetas.observe(this) { recetas ->
            adapter.submitList(recetas)
            binding.emptyView.isVisible = recetas.isEmpty()
        }
    }
}

class RecetasPorCategoriaViewModel(private val categoria: String) : ViewModel() {

    private val _recetas = MutableLiveData<List<Receta>>()
    val recetas: LiveData<List<Receta>> = _recetas

    private val database = FirebaseDatabase.getInstance()
    private var listener: ValueEventListener? = null

    init {
        cargarRecetasPorCategoria()
    }

    private fun cargarRecetasPorCategoria() {
        val recetasRef = database.getReference("recetas")
        val query = recetasRef.orderByChild("categorias").equalTo(categoria)

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val listaRecetas = mutableListOf<Receta>()
                snapshot.children.forEach { data ->
                    val receta = data.getValue(Receta::class.java)
                    receta?.let { listaRecetas.add(it) }
                }
                _recetas.postValue(listaRecetas.sortedByDescending { it.fechaPublicacion })
            }

            override fun onCancelled(error: DatabaseError) {
                _recetas.postValue(emptyList())
            }
        }
        query.addValueEventListener(listener!!)
    }

    override fun onCleared() {
        super.onCleared()
        listener?.let {
            database.getReference("recetas").removeEventListener(it)
        }
    }
}

class RecetasPorCategoriaViewModelFactory(private val categoria: String) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RecetasPorCategoriaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RecetasPorCategoriaViewModel(categoria) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
