package com.example.proyecto.login_user

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyecto.CargaActivity
import com.example.proyecto.data.cache.AppDatabase
import com.example.proyecto.data.cache.CachedUserDao
import com.example.proyecto.databinding.ActivityLoginUserBinding
import com.example.proyecto.register_user.RegisterUser
import com.example.proyecto.util.AppConstants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class login_user : AppCompatActivity() {

    private lateinit var binding: ActivityLoginUserBinding
    private lateinit var cachedUserDao: CachedUserDao
    private lateinit var firebaseAuth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        cachedUserDao = AppDatabase.getDatabase(applicationContext).cachedUserDao()
        firebaseAuth = FirebaseAuth.getInstance()

        binding.botonLoginUser.setOnClickListener { realizarLoginConFirebase() }
        binding.btnRegisterUser.setOnClickListener { irARegistro() }
    }

    private fun realizarLoginConFirebase() {
        val email = binding.LoginEditTextEmail.text.toString().trim()
        val password = binding.LoginEditTextContrasena.text.toString().trim()

        if (email.isEmpty()) {
            binding.LoginEditTextEmail.error = "El email es requerido"
            return
        }

        if (password.isEmpty()) {
            binding.LoginEditTextContrasena.error = "La contraseña es requerida"
            return
        }

        binding.botonLoginUser.isEnabled = false
        binding.botonLoginUser.text = "Iniciando sesión..."

        lifecycleScope.launch {
            try {
                val authResult = firebaseAuth.signInWithEmailAndPassword(email, password).await()
                val firebaseUser = authResult.user

                if (firebaseUser == null) {
                    Toast.makeText(this@login_user, "Error de autenticación.", Toast.LENGTH_LONG).show()
                    resetLoginButton()
                    return@launch
                }

                val userProfile = withContext(Dispatchers.IO) {
                    cachedUserDao.getUserByUid(firebaseUser.uid)
                }

                if (userProfile == null) {
                     Toast.makeText(this@login_user, "Perfil de usuario no encontrado en la base de datos .", Toast.LENGTH_LONG).show()
                     resetLoginButton()
                     return@launch
                }

                Toast.makeText(this@login_user, "¡Login exitoso!", Toast.LENGTH_SHORT).show()
                
                val userFullName = "${userProfile.nombre} ${userProfile.apellido}".trim()

                val prefs = getSharedPreferences(AppConstants.PREFS_NAME, MODE_PRIVATE)
                prefs.edit()
                    .putString(AppConstants.KEY_LOGGED_IN_USERNAME, userProfile.username)
                    .putString(AppConstants.KEY_USER_NAME, userFullName)
                    .putString(AppConstants.KEY_USER_PROFILE_IMAGE_URL, userProfile.imagenPerfilUrl)
                    .putBoolean("is_logged_in", true)
                    .apply()

                val intent = Intent(this@login_user, CargaActivity::class.java)
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()

            } catch (e: Exception) {
                val errorMessage = when (e) {
                    is FirebaseAuthInvalidUserException -> "No existe una cuenta con este email."
                    is FirebaseAuthInvalidCredentialsException -> "Contraseña incorrecta."
                    else -> "Error de autenticación: ${e.message}"
                }
                Toast.makeText(this@login_user, errorMessage, Toast.LENGTH_LONG).show()
                resetLoginButton()
            }
        }
    }

    private fun resetLoginButton() {
        binding.botonLoginUser.isEnabled = true
        binding.botonLoginUser.text = "Iniciar Sesión"
    }

    private fun irARegistro() {
        val intent = Intent(this, RegisterUser::class.java)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        val prefs = getSharedPreferences(AppConstants.PREFS_NAME, MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)

        if (isLoggedIn) {
            val intent = Intent(this, CargaActivity::class.java)
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
            startActivity(intent)
            finish()
        }
    }
}
