package com.example.proyecto.principal.NavbarSide.ui.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.switchMap
import com.example.proyecto.data.Receta
import com.example.proyecto.data.cache.AppDatabase
import com.example.proyecto.data.cache.CachedUserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import kotlinx.coroutines.tasks.await

class DetalleRecetaViewModel(application: Application, private val recetaId: String) : AndroidViewModel(application) {

    private val _receta = MutableLiveData<Receta?>()
    val receta: LiveData<Receta?> = _receta

    private val userDao = AppDatabase.getDatabase(application).cachedUserDao()
    val autor: LiveData<CachedUserEntity?>

    private val _esFavorito = MutableLiveData<Boolean>()
    val esFavorito: LiveData<Boolean> = _esFavorito

    private val auth = FirebaseAuth.getInstance()
    private val database = FirebaseDatabase.getInstance()
    private var favoritoListener: ValueEventListener? = null

    init {
        cargarReceta()
        observarEstadoFavorito()

        autor = _receta.switchMap { currentReceta ->
            if (currentReceta?.userCreatorUsername != null) {
                userDao.getUserByUsernameLiveData(currentReceta.userCreatorUsername)
            } else {
                MutableLiveData<CachedUserEntity?>(null)
            }
        }
    }

    private fun cargarReceta() {
        val recetaRef = database.getReference("recetas").child(recetaId)
        recetaRef.addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _receta.postValue(snapshot.getValue(Receta::class.java))
            }

            override fun onCancelled(error: DatabaseError) {
                _receta.postValue(null)
            }
        })
    }

    private fun observarEstadoFavorito() {
        val currentUser = auth.currentUser
        if (currentUser == null) {
            _esFavorito.postValue(false)
            return
        }

        val favoritoRef = database.getReference("user_favoritos").child(currentUser.uid).child(recetaId)
        
        favoritoListener = favoritoRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                _esFavorito.postValue(snapshot.exists())
            }

            override fun onCancelled(error: DatabaseError) {
                _esFavorito.postValue(false)
            }
        })
    }

    suspend fun onFavoritoClicked() {
        val currentUser = auth.currentUser ?: return
        val esFavoritoActual = _esFavorito.value ?: false
        
        val favoritoRef = database.getReference("user_favoritos").child(currentUser.uid).child(recetaId)

        if (esFavoritoActual) {
            favoritoRef.removeValue().await()
        } else {
            favoritoRef.setValue(true).await()
        }
    }

    override fun onCleared() {
        super.onCleared()
        favoritoListener?.let {
            val currentUser = auth.currentUser
            if (currentUser != null) {
                database.getReference("user_favoritos").child(currentUser.uid).child(recetaId).removeEventListener(it)
            }
        }
    }
}

class DetalleRecetaViewModelFactory(
    private val application: Application,
    private val recetaId: String
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(DetalleRecetaViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return DetalleRecetaViewModel(application, recetaId) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
