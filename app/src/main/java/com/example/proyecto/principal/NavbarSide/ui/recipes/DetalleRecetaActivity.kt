package com.example.proyecto.principal.NavbarSide.ui.recipes

import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.bumptech.glide.Glide
import com.example.proyecto.R
import com.example.proyecto.data.Receta
import com.example.proyecto.databinding.ActivityDetalleRecetaBinding
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalleRecetaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetalleRecetaBinding

    private val recetaId: String by lazy {
        intent.getStringExtra("RECETA_ID") ?: ""
    }

    private val viewModel: DetalleRecetaViewModel by viewModels {
        DetalleRecetaViewModelFactory(application, recetaId)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetalleRecetaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (recetaId.isEmpty()) {
            Toast.makeText(this, "Error: No se pudo cargar la receta.", Toast.LENGTH_LONG).show()
            finish()
            return
        }

        setupListeners()
        observeViewModel()
    }

    private fun setupListeners() {
        binding.btnRegresar.setOnClickListener { finish() }
        
        binding.btnFavorito.setOnClickListener {
            lifecycleScope.launch {
                viewModel.onFavoritoClicked()
            }
        }
    }

    private fun observeViewModel() {
        viewModel.receta.observe(this) { receta ->
            if (receta != null) {
                bindRecetaData(receta)
            } else {
                Toast.makeText(this, "La receta ya no está disponible.", Toast.LENGTH_LONG).show()
                finish()
            }
        }

        viewModel.autor.observe(this) { autor ->
            if (autor != null) {
                val autorImageUrl = autor.imagenPerfilUrl
                if (!autorImageUrl.isNullOrEmpty()) {
                    Glide.with(this)
                        .load(autorImageUrl)
                        .placeholder(R.drawable.user_default)
                        .error(R.drawable.user_default)
                        .circleCrop()
                        .into(binding.imageViewAutorDetalle)
                } else {
                    binding.imageViewAutorDetalle.setImageResource(R.drawable.user_default)
                }
            }
        }

        viewModel.esFavorito.observe(this) { esFavorito ->
            if (esFavorito) {
                binding.btnFavorito.setImageResource(R.drawable.ic_favorite_border)
            } else {
                binding.btnFavorito.setImageResource(R.drawable.ic_hearth)
            }
        }
    }

    private fun bindRecetaData(receta: Receta) {
        with(binding) {
            textViewTituloDetalle.text = receta.titulo
            
            val authorNameToDisplay = if (!receta.userCreatorFullName.isNullOrEmpty()) {
                receta.userCreatorFullName
            } else {
                receta.userCreatorUsername
            }
            textViewAutorDetalle.text = "Por: $authorNameToDisplay"

            val sdf = SimpleDateFormat("dd 'de' MMMM 'de' yyyy", Locale("es", "ES"))
            textViewFechaDetalle.text = sdf.format(Date(receta.fechaPublicacion))

            textViewDificultadDetalle.text = receta.dificultad
            textViewTiempoDetalle.text = receta.tiempoPreparacion
            textViewCostoDetalle.text = receta.costoAproximado
            textViewIngredientesDetalle.text = receta.ingredientes
            textViewPreparacionDetalle.text = receta.preparacion
            textViewCategoriaDetalle.text = "Categoría: ${receta.categorias}"
            textViewEstacionDetalle.text = "Estación: ${receta.estacion}"

            Glide.with(this@DetalleRecetaActivity)
                .load(receta.imagenRecetaUrl)
                .placeholder(R.drawable.ic_placeholder_image)
                .error(R.drawable.ic_placeholder_image)
                .into(imageViewRecetaDetalle)
        }
    }
}
