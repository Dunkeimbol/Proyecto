package com.example.proyecto.principal.NavbarSide.ui.perfil

import androidx.fragment.app.Fragment
import androidx.viewpager2.adapter.FragmentStateAdapter
import com.example.proyecto.principal.NavbarSide.ui.perfil.Favoritos.Perfil_FavoritosFragment
import com.example.proyecto.principal.NavbarSide.ui.perfil.Principal.Perfil_PrincipalFragment

class PerfilPagerAdapter(fragment: Fragment) : FragmentStateAdapter(fragment) {

    override fun getItemCount(): Int = 2 // Tenemos dos pestañas: Mis Recetas y Favoritos

    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> Perfil_PrincipalFragment() // Fragmento para "Mis Recetas"
            1 -> Perfil_FavoritosFragment() // Fragmento para "Favoritos"
            else -> throw IllegalStateException("Posición de pestaña no válida: $position")
        }
    }
}