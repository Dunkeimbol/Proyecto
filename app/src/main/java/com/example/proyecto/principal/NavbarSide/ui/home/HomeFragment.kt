package com.example.proyecto.principal.NavbarSide.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.proyecto.R
import com.example.proyecto.principal.Buttom.Category.CategoriaFragment
import com.example.proyecto.principal.Buttom.Coleccion.ColeccionesFragment
import com.example.proyecto.principal.Buttom.Novelty.NovedadesFragment

class HomeFragment : Fragment() {
    private var btnCategoria: Button? = null
    private var btnNovedad: Button? = null
    private var btnColeccion: Button? = null
    private var selectedButton: Button? = null


    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_home, container, false)

        btnCategoria = view.findViewById<Button>(R.id.btnCategoria)
        btnNovedad = view.findViewById<Button>(R.id.btnNovedad)
        btnColeccion = view.findViewById<Button>(R.id.btnColeccion)

        if (savedInstanceState == null) {
            cargarFragmentInterno(CategoriaFragment())
            selectedButton = btnCategoria
            establecerEstadoBoton(selectedButton!!, true)
        } else {
            if (selectedButton == null) { //
                selectedButton = btnCategoria
                establecerEstadoBoton(selectedButton!!, true)
            } else {
                establecerEstadoBoton(selectedButton!!, true)
            }
        }


        btnCategoria!!.setOnClickListener(View.OnClickListener { v: View? ->
            handleButtonClick(btnCategoria)
            cargarFragmentInterno(CategoriaFragment())
        })

        btnNovedad!!.setOnClickListener(View.OnClickListener { v: View? ->
            handleButtonClick(btnNovedad)
            cargarFragmentInterno(NovedadesFragment())
        })

        btnColeccion!!.setOnClickListener(View.OnClickListener { v: View? ->
            handleButtonClick(btnColeccion)
            cargarFragmentInterno(ColeccionesFragment())
        })

        return view
    }

    private fun handleButtonClick(clickedButton: Button?) {
        if (selectedButton != null && selectedButton !== clickedButton) {
            establecerEstadoBoton(selectedButton!!, false)
        }

        selectedButton = clickedButton
        establecerEstadoBoton(selectedButton!!, true)
    }

    private fun establecerEstadoBoton(button: Button, seleccionado: Boolean) {
        if (seleccionado) {
            button.setBackgroundTintList(
                ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.color_seleccionado
                )
            )
            button.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.white))
        } else {
            button.setBackgroundTintList(
                ContextCompat.getColorStateList(
                    requireContext(),
                    R.color.color_por_defecto
                )
            )
            button.setTextColor(ContextCompat.getColorStateList(requireContext(), R.color.black))
        }
    }


    private fun cargarFragmentInterno(fragment: Fragment) {
        getChildFragmentManager()
            .beginTransaction()
            .replace(R.id.contenedorInterno, fragment)
            .commit()
    }
}