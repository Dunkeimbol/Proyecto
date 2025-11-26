package com.example.proyecto.principal.NavbarSide.ui.perfil.Principal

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
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.tasks.await

class PerfilPrincipalViewModel(application: Application) : AndroidViewModel(application) {

    private val _recetasDelUsuario = MutableLiveData<List<Receta>>()
    val recetasDelUsuario: LiveData<List<Receta>> = _recetasDelUsuario

    private val database = FirebaseDatabase.getInstance()
    private val storage = FirebaseStorage.getInstance()
    private val auth = FirebaseAuth.getInstance()
    private var listener: ValueEventListener? = null

    init {
        cargarRecetasDelUsuario()
    }

    private fun cargarRecetasDelUsuario() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _recetasDelUsuario.postValue(emptyList())
            return
        }

        val recetasRef = database.getReference("recetas")
        val query = recetasRef.orderByChild("userCreatorUid").equalTo(currentUser.uid)

        listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val listaRecetas = mutableListOf<Receta>()
                snapshot.children.forEach { data ->
                    val receta = data.getValue(Receta::class.java)
                    receta?.let { listaRecetas.add(it) }
                }
                _recetasDelUsuario.postValue(listaRecetas.sortedByDescending { it.fechaPublicacion })
            }

            override fun onCancelled(error: DatabaseError) {
                _recetasDelUsuario.postValue(emptyList())
            }
        }
        query.addValueEventListener(listener!!)
    }

    suspend fun eliminarReceta(receta: Receta) {
        receta.id?.let {
            database.getReference("recetas").child(it).removeValue().await()
        }
        
        receta.imagenRecetaUrl?.let {
            if (it.isNotEmpty()) {
                try {
                    storage.getReferenceFromUrl(it).delete().await()
                } catch (e: Exception) {
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        listener?.let {
            database.getReference("recetas").removeEventListener(it)
        }
    }
}
