package com.example.proyecto.principal.Buttom.Category

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.proyecto.R
import com.example.proyecto.principal.Buttom.Category.CategoriaAdapter.OnCategoriaClickListener

class CategoriaFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_categoria, container, false)
        val recyclerView = view.findViewById<RecyclerView>(R.id.recyclerViewCategorias)
        
        recyclerView.layoutManager = GridLayoutManager(requireContext(), 2)

        val categorias: MutableList<CategoriaItem> = ArrayList()

        categorias.add(CategoriaItem("Arroces", R.drawable.fondo_arrozblanco, R.drawable.ic_rice))
        categorias.add(CategoriaItem("Ensalada", R.drawable.fondo_ensalada, R.drawable.ic_plant))
        categorias.add(
            CategoriaItem(
                "Pastas y Pizzas",
                R.drawable.fondo_pizza,
                R.drawable.icon_plato
            )
        )
        categorias.add(
            CategoriaItem(
                "Verduras",
                R.drawable.fondo_verduras,
                R.drawable.ic_cubiertos
            )
        )
        categorias.add(
            CategoriaItem(
                "Sopas,Pures y Cremas",
                R.drawable.fondo_sopa,
                R.drawable.ic_cubiertos
            )
        )
        categorias.add(CategoriaItem("Menestras", R.drawable.fondo_menestra, R.drawable.icon_plato))
        
        val adapter =
            CategoriaAdapter(categorias, { categoria ->
                abrirRecetasPorCategoria(categoria.nombre)
            })
        
        recyclerView.adapter = adapter
        return view
    }

    private fun abrirRecetasPorCategoria(categoria: String) {
        val intent = Intent(requireContext(), RecetasPorCategoriaActivity::class.java)
        intent.putExtra("categoria", categoria)
        startActivity(intent)
    }

    data class CategoriaItem(val nombre: String, val fondoResId: Int, val iconoResId: Int)

    companion object {
        fun newInstance(): CategoriaFragment {
            return CategoriaFragment()
        }
    }
}
