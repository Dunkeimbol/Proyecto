package com.example.proyecto.principal.NavbarSide.ui.perfil.Principal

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

class RecetasUsuarioAdapter : ListAdapter<Receta, RecetasUsuarioAdapter.RecetaViewHolder>(RecetaDiffCallback()) {

    var onItemLongClickListener: ((Receta) -> Unit)? = null

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecetaViewHolder {
        return RecetaViewHolder.from(parent)
    }

    override fun onBindViewHolder(holder: RecetaViewHolder, position: Int) {
        val receta = getItem(position)
        holder.bind(receta, onItemLongClickListener)
    }

    class RecetaViewHolder private constructor(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageViewReceta: ImageView = itemView.findViewById(R.id.imageViewReceta)
        private val textViewTituloReceta: TextView = itemView.findViewById(R.id.textViewTituloReceta)
        private val textViewAutorReceta: TextView = itemView.findViewById(R.id.textViewAutorReceta)

        fun bind(receta: Receta, longClickListener: ((Receta) -> Unit)?) {
            textViewTituloReceta.text = receta.titulo
            textViewAutorReceta.text = receta.userCreatorUsername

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
            
            itemView.setOnLongClickListener {
                longClickListener?.invoke(receta)
                true
            }
        }

        companion object {
            fun from(parent: ViewGroup): RecetaViewHolder {
                val layoutInflater = LayoutInflater.from(parent.context)
                val view = layoutInflater.inflate(R.layout.item_receta_usuario, parent, false)
                return RecetaViewHolder(view)
            }
        }
    }
}

class RecetaDiffCallback : DiffUtil.ItemCallback<Receta>() {
    override fun areItemsTheSame(oldItem: Receta, newItem: Receta): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Receta, newItem: Receta): Boolean {
        return oldItem == newItem
    }
}
