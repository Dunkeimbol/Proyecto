package com.example.proyecto.principal.Buttom.Novelty

import android.content.Intent
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.proyecto.R
import com.example.proyecto.data.Receta
import com.example.proyecto.principal.NavbarSide.ui.recipes.DetalleRecetaActivity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class NovedadesAdapter : ListAdapter<Receta, NovedadesAdapter.NovedadViewHolder>(NovedadDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NovedadViewHolder {
        return NovedadViewHolder.from(parent)
    }

    override fun onBindViewHolder(holder: NovedadViewHolder, position: Int) {
        val receta = getItem(position)
        holder.bind(receta)
    }

    class NovedadViewHolder private constructor(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageViewReceta: ImageView = itemView.findViewById(R.id.imageViewReceta)
        private val textViewTitulo: TextView = itemView.findViewById(R.id.textViewTitulo)
        private val textViewAutor: TextView = itemView.findViewById(R.id.textViewAutor)
        private val textViewFecha: TextView = itemView.findViewById(R.id.textViewFecha)

        fun bind(receta: Receta) {
            textViewTitulo.text = receta.titulo

            // SOLUCIÓN: Mostrar siempre el nombre de usuario en las listas.
            textViewAutor.text = itemView.context.getString(R.string.author_format, receta.userCreatorUsername)

            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            textViewFecha.text = sdf.format(Date(receta.fechaPublicacion))

            Glide.with(itemView.context)
                .load(receta.imagenRecetaUrl)
                .placeholder(R.drawable.ic_placeholder_image)
                .error(R.drawable.ic_placeholder_image)
                .centerCrop()
                .into(imageViewReceta)

            itemView.setOnClickListener {
                val context = itemView.context
                val intent = Intent(context, DetalleRecetaActivity::class.java).apply {
                    putExtra("RECETA_ID", receta.id)
                }
                context.startActivity(intent)
            }
        }

        companion object {
            fun from(parent: ViewGroup): NovedadViewHolder {
                val layoutInflater = LayoutInflater.from(parent.context)
                val view = layoutInflater.inflate(R.layout.item_novedad, parent, false)
                return NovedadViewHolder(view)
            }
        }
    }
}

class NovedadDiffCallback : DiffUtil.ItemCallback<Receta>() {
    override fun areItemsTheSame(oldItem: Receta, newItem: Receta): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Receta, newItem: Receta): Boolean {
        return oldItem == newItem
    }
}
