package com.example.proyecto.principal.Buttom.Category

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.principal.Buttom.Category.CategoriaFragment.CategoriaItem

class CategoriaAdapter(
    private val categorias: MutableList<CategoriaItem>,
    private val listener: OnCategoriaClickListener
) : RecyclerView.Adapter<CategoriaAdapter.CategoriaViewHolder>() {
    fun interface OnCategoriaClickListener {
        fun onCategoriaClick(categoria: CategoriaItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CategoriaViewHolder {
        val view =
            LayoutInflater.from(parent.context).inflate(R.layout.item_categoria, parent, false)
        return CategoriaViewHolder(view)
    }

    override fun onBindViewHolder(holder: CategoriaViewHolder, position: Int) {
        val categoria = categorias[position]
        holder.bind(categoria, listener)
    }

    override fun getItemCount(): Int {
        return categorias.size
    }

    class CategoriaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val imageFondo: ImageView = itemView.findViewById(R.id.imageCategoriaFondo)
        private val imageIcono: ImageView = itemView.findViewById(R.id.imageCategoriaIcono)
        private val textNombre: TextView = itemView.findViewById(R.id.textCategoriaNombre)

        fun bind(categoria: CategoriaItem, listener: OnCategoriaClickListener) {
            imageFondo.setImageResource(categoria.fondoResId)
            imageIcono.setImageResource(categoria.iconoResId)
            textNombre.text = categoria.nombre
            itemView.setOnClickListener { listener.onCategoriaClick(categoria) }
        }
    }
}
