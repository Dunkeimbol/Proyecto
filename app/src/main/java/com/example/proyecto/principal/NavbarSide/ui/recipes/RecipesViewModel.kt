package com.example.proyecto.principal.NavbarSide.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.proyecto.data.Receta
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener

class RecipesViewModel(application: Application) : AndroidViewModel(application) {

    private val _todasLasRecetas = MutableLiveData<List<Receta>>()
    val todasLasRecetas: LiveData<List<Receta>> = _todasLasRecetas

    private val database = FirebaseDatabase.getInstance()
    private var listener: ValueEventListener? = null

    init {
        cargarTodasLasRecetas()
    }

    private fun cargarTodasLasRecetas() {
        val recetasRef = database.getReference("recetas")

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val listaRecetas = mutableListOf<Receta>()
                snapshot.children.forEach { data ->
                    val receta = data.getValue(Receta::class.java)
                    receta?.let { listaRecetas.add(it) }
                }
                _todasLasRecetas.postValue(listaRecetas.sortedByDescending { it.fechaPublicacion })
            }

            override fun onCancelled(error: DatabaseError) {
                _todasLasRecetas.postValue(emptyList())
            }
        }
        recetasRef.addValueEventListener(listener!!)
    }

    override fun onCleared() {
        super.onCleared()
        listener?.let {
            database.getReference("recetas").removeEventListener(it)
        }
    }
}
