package com.example.proyecto.principal.NavbarSide.ui.perfil.Editar

import android.app.Activity
import android.app.Application
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore

import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

import androidx.lifecycle.viewModelScope
import com.bumptech.glide.Glide
import com.example.proyecto.R
import com.example.proyecto.data.cache.AppDatabase
import com.example.proyecto.data.cache.CachedUserEntity
import com.example.proyecto.databinding.ActivityEditarPerfilBinding
import com.example.proyecto.util.AppConstants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext


class EditarPerfilActivity : AppCompatActivity() {

    private lateinit var binding: ActivityEditarPerfilBinding
    private val viewModel: EditarPerfilViewModel by viewModels()

    private var nuevaImagenUri: Uri? = null

    private val galleryLauncher = registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            result.data?.data?.let {
                nuevaImagenUri = it
                Glide.with(this).load(it).circleCrop().into(binding.imageViewEditarFoto)
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityEditarPerfilBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnCambiarFoto.setOnClickListener { galleryLauncher.launch(Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI)) }
        binding.btnCancelar.setOnClickListener { finish() }
        binding.btnGuardar.setOnClickListener {
            val nombre = binding.editTextEditarNombre.text.toString().trim()
            val apellido = binding.editTextEditarApellido.text.toString().trim()

            if (nombre.isEmpty() || apellido.isEmpty()) {
                Toast.makeText(this, "Nombre y apellido no pueden estar vacíos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            viewModel.guardarCambios(nombre, apellido, nuevaImagenUri)
        }
    }

    private fun observeViewModel() {
        viewModel.usuario.observe(this) { usuario ->
            if (usuario != null) {
                binding.editTextEditarNombre.setText(usuario.nombre)
                binding.editTextEditarApellido.setText(usuario.apellido)
                binding.editTextUsername.setText(usuario.username)
                Glide.with(this).load(usuario.imagenPerfilUrl).circleCrop().placeholder(R.drawable.user_default).into(binding.imageViewEditarFoto)
            } else {
                Toast.makeText(this, "Error al cargar los datos del usuario", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        viewModel.updateState.observe(this) { state ->
            binding.btnGuardar.isEnabled = state !is UpdateState.Loading

            when (state) {
                is UpdateState.Success -> {
                    Toast.makeText(this, "Perfil actualizado correctamente", Toast.LENGTH_SHORT).show()
                    setResult(Activity.RESULT_OK)
                    finish()
                }
                is UpdateState.Error -> {
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
                else -> {}
            }
        }
    }
}


sealed class UpdateState {
    object Idle : UpdateState()
    object Loading : UpdateState()
    object Success : UpdateState()
    data class Error(val message: String) : UpdateState()
}

class EditarPerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val userDao = AppDatabase.getDatabase(application).cachedUserDao()
    private val auth = FirebaseAuth.getInstance()
    private val storage = FirebaseStorage.getInstance()

    private val _usuario = MutableLiveData<CachedUserEntity?>()
    val usuario: LiveData<CachedUserEntity?> = _usuario

    private val _updateState = MutableLiveData<UpdateState>(UpdateState.Idle)
    val updateState: LiveData<UpdateState> = _updateState

    init {
        cargarDatosUsuario()
    }

    private fun cargarDatosUsuario() {
        viewModelScope.launch(Dispatchers.IO) {
            val uid = auth.currentUser?.uid
            if (uid == null) {
                _usuario.postValue(null)
                return@launch
            }
            _usuario.postValue(userDao.getUserByUid(uid))
        }
    }

    fun guardarCambios(nombre: String, apellido: String, nuevaImagenUri: Uri?) {
        viewModelScope.launch {
            _updateState.value = UpdateState.Loading
            try {
                val currentUser = auth.currentUser
                val userProfile = _usuario.value

                if (currentUser == null || userProfile == null) {
                    _updateState.value = UpdateState.Error("No se pudo identificar al usuario.")
                    return@launch
                }

                var nuevaImagenUrl: String? = null
                if (nuevaImagenUri != null) {
                    nuevaImagenUrl = subirNuevaImagen(nuevaImagenUri)
                }

                val profileUpdates = UserProfileChangeRequest.Builder()
                    .setDisplayName("$nombre $apellido".trim())
                if (nuevaImagenUrl != null) {
                    profileUpdates.setPhotoUri(Uri.parse(nuevaImagenUrl))
                }
                currentUser.updateProfile(profileUpdates.build()).await()

                val perfilActualizado = userProfile.copy(
                    nombre = nombre,
                    apellido = apellido,
                    imagenPerfilUrl = nuevaImagenUrl ?: userProfile.imagenPerfilUrl
                )
                withContext(Dispatchers.IO) {
                    userDao.updateUser(perfilActualizado)
                }

                val prefs = getApplication<Application>().getSharedPreferences(AppConstants.PREFS_NAME, AppCompatActivity.MODE_PRIVATE)
                prefs.edit()
                    .putString(AppConstants.KEY_USER_NAME, "$nombre $apellido".trim())
                    .putString(AppConstants.KEY_USER_PROFILE_IMAGE_URL, perfilActualizado.imagenPerfilUrl)
                    .apply()

                _updateState.value = UpdateState.Success

            } catch (e: Exception) {
                _updateState.value = UpdateState.Error("Error al guardar los cambios: ${e.message}")
            }
        }
    }

    private suspend fun subirNuevaImagen(uri: Uri): String {
        val uid = auth.currentUser!!.uid
        val imageRef = storage.reference.child("profile_images/$uid.jpg")
        imageRef.putFile(uri).await()
        return imageRef.downloadUrl.await().toString()
    }
}
