package com.example.proyecto.principal.NavbarSide.ui.perfil.Favoritos

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.proyecto.data.Receta
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await

class PerfilFavoritosViewModel(application: Application) : AndroidViewModel(application) {

    private val _recetasFavoritas = MutableLiveData<List<Receta>>()
    val recetasFavoritas: LiveData<List<Receta>> = _recetasFavoritas

    private val database = FirebaseDatabase.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var listener: ValueEventListener? = null

    init {
        cargarRecetasFavoritas()
    }

    private fun cargarRecetasFavoritas() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _recetasFavoritas.postValue(emptyList())
            return
        }

        val favoritosRef = database.getReference("user_favoritos").child(currentUser.uid)

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val idsFavoritos = snapshot.children.map { it.key!! }
                if (idsFavoritos.isEmpty()) {
                    _recetasFavoritas.postValue(emptyList())
                } else {
                    obtenerDetallesDeRecetas(idsFavoritos)
                }
            }

            override fun onCancelled(error: DatabaseError) {
                _recetasFavoritas.postValue(emptyList())
            }
        }
        favoritosRef.addValueEventListener(listener!!)
    }

    private fun obtenerDetallesDeRecetas(ids: List<String>) {
        val recetasRef = database.getReference("recetas")
        val listaRecetas = mutableListOf<Receta>()
        val fetches = ids.map { id ->
            recetasRef.child(id).get().addOnSuccessListener { snapshot ->
                val receta = snapshot.getValue(Receta::class.java)
                receta?.let { listaRecetas.add(it) }
            }
        }
        
        recetasRef.get().addOnCompleteListener {
             _recetasFavoritas.postValue(listaRecetas.sortedByDescending { it.fechaPublicacion })
        }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.let {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                database.getReference("user_favoritos").child(currentUser.uid).removeEventListener(it)
            }
        }
    }
}
