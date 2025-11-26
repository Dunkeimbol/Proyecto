package com.example.proyecto.principal.NavbarSide.ui.perfil.AgregarReceta

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.proyecto.R
import com.example.proyecto.data.Receta
import com.example.proyecto.databinding.ActivityAgregarRecetaBinding
import com.example.proyecto.login_user.login_user
import com.example.proyecto.util.AppConstants
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import java.util.Date
import java.util.UUID

class AgregarRecetaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAgregarRecetaBinding
    private var imagenUri: Uri? = null

    private lateinit var firebaseAuth: FirebaseAuth
    private lateinit var database: FirebaseDatabase
    private lateinit var storage: FirebaseStorage

    private val pickImageLauncher = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            imagenUri = it
            binding.imageViewReceta.setImageURI(it)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAgregarRecetaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        firebaseAuth = FirebaseAuth.getInstance()
        database = FirebaseDatabase.getInstance()
        storage = FirebaseStorage.getInstance()

        if (firebaseAuth.currentUser == null) {
            Toast.makeText(this, "Error: Sesión no válida.", Toast.LENGTH_LONG).show()
            forzarLogin()
            return
        }

        setupSpinners()
        setupListeners()
    }

    private fun setupListeners() {
        binding.btnCargarImagen.setOnClickListener { abrirGaleria() }
        binding.GuardarReceta.setOnClickListener { guardarRecetaEnFirebase() }
        binding.CancelarReceta.setOnClickListener { finish() }
    }

    private fun abrirGaleria() {
        pickImageLauncher.launch("image/*")
    }

    private fun guardarRecetaEnFirebase() {
        val titulo = binding.editTextTituloReceta.text.toString().trim()
        val ingredientes = binding.editTextIngredientesReceta.text.toString().trim()
        val preparacion = binding.editTextPreparacionReceta.text.toString().trim()
        val dificultad = binding.spinnerDificultadReceta.text.toString()
        val estacion = binding.spinnerEstacionReceta.text.toString()
        val tiempo = binding.spinnerTiempoReceta.text.toString()
        val costo = binding.spinnerCostoReceta.text.toString()
        val categorias = binding.spinnerCategoriasReceta.text.toString()

        if (titulo.isEmpty() || ingredientes.isEmpty() || preparacion.isEmpty() || categorias.isEmpty() || imagenUri == null) {
            Toast.makeText(this, "Por favor, completa todos los campos y selecciona una imagen.", Toast.LENGTH_LONG).show()
            return
        }

        binding.GuardarReceta.isEnabled = false
        binding.progressBar.visibility = View.VISIBLE

        lifecycleScope.launch {
            try {
                val imageUrl = subirImagen(imagenUri!!)

                val currentUser = firebaseAuth.currentUser!!
                val prefs = getSharedPreferences(AppConstants.PREFS_NAME, MODE_PRIVATE)
                val userFullName = prefs.getString(AppConstants.KEY_USER_NAME, currentUser.displayName ?: "")
                val userName = prefs.getString(AppConstants.KEY_LOGGED_IN_USERNAME, "")

                val databaseRef = database.getReference("recetas")
                val recetaId = databaseRef.push().key!!

                val nuevaReceta = Receta(
                    id = recetaId,
                    titulo = titulo,
                    ingredientes = ingredientes,
                    preparacion = preparacion,
                    dificultad = dificultad,
                    estacion = estacion,
                    tiempoPreparacion = tiempo,
                    costoAproximado = costo,
                    categorias = categorias,
                    imagenRecetaUrl = imageUrl,
                    userCreatorUid = currentUser.uid,
                    userCreatorUsername = userName,
                    userCreatorFullName = userFullName,
                    fechaPublicacion = Date().time
                )
                databaseRef.child(recetaId).setValue(nuevaReceta).await()
                Toast.makeText(this@AgregarRecetaActivity, "¡Receta guardada con éxito!", Toast.LENGTH_LONG).show()
                setResult(RESULT_OK)
                finish()

            } catch (e: Exception) {
                Toast.makeText(this@AgregarRecetaActivity, "Error al guardar: ${e.message}", Toast.LENGTH_LONG).show()
                binding.GuardarReceta.isEnabled = true
                binding.progressBar.visibility = View.GONE
            }
        }
    }

    private suspend fun subirImagen(uri: Uri): String {
        val storageRef = storage.reference
        val imageFileName = "recetas/${UUID.randomUUID()}.jpg"
        val imageRef = storageRef.child(imageFileName)
        imageRef.putFile(uri).await()
        return imageRef.downloadUrl.await().toString()
    }


    private fun setupSpinners() {
        val categoriasArray = resources.getStringArray(R.array.Categorias)
        val categoriasAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, categoriasArray)
        binding.spinnerCategoriasReceta.setAdapter(categoriasAdapter)

        val dificultadArray = resources.getStringArray(R.array.Dificultad)
        val dificultadAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, dificultadArray)
        binding.spinnerDificultadReceta.setAdapter(dificultadAdapter)

        val estacionArray = resources.getStringArray(R.array.Estacion)
        val estacionAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, estacionArray)
        binding.spinnerEstacionReceta.setAdapter(estacionAdapter)

        val tiempoArray = resources.getStringArray(R.array.Tiempo)
        val tiempoAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, tiempoArray)
        binding.spinnerTiempoReceta.setAdapter(tiempoAdapter)

        val costoArray = resources.getStringArray(R.array.Dinero)
        val costoAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, costoArray)
        binding.spinnerCostoReceta.setAdapter(costoAdapter)
    }

    private fun forzarLogin() {
        val intent = Intent(this, login_user::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
