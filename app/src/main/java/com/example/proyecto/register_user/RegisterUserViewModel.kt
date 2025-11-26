package com.example.proyecto.register_user

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.proyecto.data.cache.CachedUserDao
import com.example.proyecto.data.cache.CachedUserEntity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class RegisterUserViewModel(private val cachedUserDao: CachedUserDao) : ViewModel() {

    private val _registrationState = MutableLiveData<RegistrationState>()
    val registrationState: LiveData<RegistrationState> = _registrationState

    private val firebaseAuth = FirebaseAuth.getInstance()

    private val IMAGEN_PERFIL_URL_POR_DEFECTO = "https://png.pngtree.com/png-clipart/20191120/original/pngtree-outline-user-icon-png-image_5045523.jpg"

    fun registerUser(nombre: String, apellido: String, email: String, username: String, contrasena: String, fechaNacStr: String) {

        if (nombre.isEmpty() || apellido.isEmpty() || email.isEmpty() || username.isEmpty() || contrasena.isEmpty() || fechaNacStr.isEmpty()) {
            _registrationState.value = RegistrationState.Error("Por favor, completa todos los campos")
            return
        }

        _registrationState.value = RegistrationState.Loading

        viewModelScope.launch {
            try {
                val existingUser = withContext(Dispatchers.IO) {
                    cachedUserDao.getUserByUsername(username)
                }

                if (existingUser != null) {
                    _registrationState.postValue(RegistrationState.Error("El nombre de usuario ya está en uso."))
                    return@launch
                }

                val authResult = firebaseAuth.createUserWithEmailAndPassword(email, contrasena).await()
                val firebaseUser = authResult.user

                if (firebaseUser == null) {
                    _registrationState.postValue(RegistrationState.Error("No se pudo crear el usuario en Firebase."))
                    return@launch
                }

                val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
                val fechaNacimientoDate = sdf.parse(fechaNacStr)

                val newUserProfile = CachedUserEntity(
                    uid = firebaseUser.uid,
                    email = email,
                    nombre = nombre,
                    apellido = apellido,
                    username = username,
                    fecha_nacimiento = fechaNacimientoDate,
                    fechaRegistro = Date(),
                    imagenPerfilUrl = IMAGEN_PERFIL_URL_POR_DEFECTO
                )

                withContext(Dispatchers.IO) {
                    cachedUserDao.insertUser(newUserProfile)
                }

                _registrationState.postValue(RegistrationState.Success(newUserProfile))

            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is FirebaseAuthWeakPasswordException -> "La contraseña es demasiado débil. Debe tener al menos 6 caracteres."
                    is FirebaseAuthUserCollisionException -> "El email ya está en uso por otra cuenta."
                    else -> "Error durante el registro: ${e.message}"
                }
                _registrationState.postValue(RegistrationState.Error(errorMessage))
            }
        }
    }
}

sealed class RegistrationState {
    object Loading : RegistrationState()
    data class Success(val user: CachedUserEntity) : RegistrationState()
    data class Error(val message: String) : RegistrationState()
}

class RegisterUserViewModelFactory(private val dao: CachedUserDao) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(RegisterUserViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return RegisterUserViewModel(dao) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
