package com.example.proyecto.register_user

import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.example.proyecto.CargaActivity
import com.example.proyecto.data.cache.AppDatabase
import com.example.proyecto.databinding.ActivityRegisterUserBinding
import com.example.proyecto.util.AppConstants
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class RegisterUser : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterUserBinding

    private val viewModel: RegisterUserViewModel by viewModels {
        RegisterUserViewModelFactory(AppDatabase.getDatabase(applicationContext).cachedUserDao())
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterUserBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.editTextFechaNacimiento.setOnClickListener {
            showDatePicker()
        }

        binding.btnGuardar.setOnClickListener {
            val nombre = binding.editTextNombre.text.toString().trim()
            val apellido = binding.editTextApellido.text.toString().trim()
            val email = binding.editTextEmail.text.toString().trim()
            val username = binding.editTextUsername.text.toString().trim()
            val contrasena = binding.editTextContrasena.text.toString().trim()
            val fechaNacStr = binding.editTextFechaNacimiento.text.toString().trim()

            viewModel.registerUser(nombre, apellido, email, username, contrasena, fechaNacStr)
        }

        binding.btnCancelar.setOnClickListener {
            finish()
        }
    }

    private fun observeViewModel() {
        viewModel.registrationState.observe(this) { state ->
            when (state) {
                is RegistrationState.Loading -> {
                    binding.btnGuardar.isEnabled = false
                    Toast.makeText(this, "Registrando...", Toast.LENGTH_SHORT).show()
                }
                is RegistrationState.Success -> {
                    Toast.makeText(this, "¡Usuario registrado con éxito!", Toast.LENGTH_SHORT).show()

                    val userFullName = "${state.user.nombre} ${state.user.apellido}".trim()

                    val prefs = getSharedPreferences(AppConstants.PREFS_NAME, MODE_PRIVATE)
                    prefs.edit()
                        .putString(AppConstants.KEY_LOGGED_IN_USERNAME, state.user.username)
                        .putString(AppConstants.KEY_USER_NAME, userFullName)
                        .putString(AppConstants.KEY_USER_PROFILE_IMAGE_URL, state.user.imagenPerfilUrl)
                        .putBoolean("is_logged_in", true)
                        .apply()

                    val intent = Intent(this, CargaActivity::class.java)
                    intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                    startActivity(intent)
                    finish()
                }
                is RegistrationState.Error -> {
                    binding.btnGuardar.isEnabled = true
                    Toast.makeText(this, state.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        val datePickerDialog = DatePickerDialog(this, {
            _, selectedYear, selectedMonth, selectedDay ->
            val selectedDate = String.format(Locale.getDefault(), "%04d-%02d-%02d", selectedYear, selectedMonth + 1, selectedDay)
            binding.editTextFechaNacimiento.setText(selectedDate)
        }, year, month, day)

        datePickerDialog.datePicker.maxDate = System.currentTimeMillis()
        datePickerDialog.show()
    }
}
