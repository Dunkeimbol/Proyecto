package com.example.proyecto.principal.NavbarSide.ui.perfil

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.proyecto.R
import com.example.proyecto.databinding.FragmentPerfilBinding
import com.example.proyecto.principal.NavbarSide.navBarSideActivity
import com.example.proyecto.principal.NavbarSide.ui.perfil.AgregarReceta.AgregarRecetaActivity
import com.example.proyecto.principal.NavbarSide.ui.perfil.Editar.EditarPerfilActivity
import com.example.proyecto.util.AppConstants
import com.google.android.material.tabs.TabLayoutMediator
import java.io.File

class PerfilFragment : Fragment() {
    private var _binding: FragmentPerfilBinding? = null
    private val binding get() = _binding!!

    private val editProfileLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            loadUserData()

            val activity = requireActivity() as? navBarSideActivity
            activity?.actualizarHeaderDelUsuario()
        }
    }

    private val addRecipeLauncher: ActivityResultLauncher<Intent> = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPerfilBinding.inflate(inflater, container, false)
        val root: View = binding.root

        setupTabs()
        setupListeners()

        loadUserData()

        return root
    }

    private fun setupTabs() {
        val adapter = PerfilPagerAdapter(this)
        binding.viewPager.adapter = adapter
        TabLayoutMediator(binding.tabLayout, binding.viewPager) { tab, position ->
            tab.text = when (position) {
                0 -> "Mis Recetas"
                1 -> "Favoritos"
                else -> null
            }
        }.attach()
    }

    private fun setupListeners() {
        binding.editProfileButton.setOnClickListener {
            val intent = Intent(activity, EditarPerfilActivity::class.java)
            editProfileLauncher.launch(intent)
        }

        binding.loginButton.setOnClickListener {
            Toast.makeText(context, "Funcionalidad de login no implementada aquí.", Toast.LENGTH_SHORT).show()
        }

        binding.fabAddRecipe.setOnClickListener {
            val intent = Intent(activity, AgregarRecetaActivity::class.java)
            addRecipeLauncher.launch(intent)
        }
    }

    private fun loadUserData() {
        val prefs = requireActivity().getSharedPreferences(AppConstants.PREFS_NAME, Context.MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean(AppConstants.KEY_IS_LOGGED_IN, false)

        if (isLoggedIn) {
            binding.userLoggedContainer.visibility = View.VISIBLE
            binding.userNotLoggedContainer.visibility = View.GONE
            binding.fabAddRecipe.visibility = View.VISIBLE

            val username = prefs.getString(AppConstants.KEY_LOGGED_IN_USERNAME, "")
            val name = prefs.getString(AppConstants.KEY_USER_NAME, "Usuario")
            val profileImageUrl = prefs.getString(AppConstants.KEY_USER_PROFILE_IMAGE_URL, null)

            binding.textViewName.text = name
            binding.textViewUsername.text = "@$username"

            if (!profileImageUrl.isNullOrEmpty()) {
                val loadable = if (profileImageUrl.startsWith("http")) {
                    profileImageUrl
                } else {
                    File(profileImageUrl)
                }
                
                Glide.with(this)
                    .load(loadable)
                    .apply(RequestOptions.circleCropTransform())
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.user_default)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .skipMemoryCache(true)
                    .into(binding.imageViewProfile)
            } else {
                Glide.with(this)
                    .load(R.drawable.user_default)
                    .apply(RequestOptions.circleCropTransform())
                    .into(binding.imageViewProfile)
            }
        } else {
            binding.userLoggedContainer.visibility = View.GONE
            binding.userNotLoggedContainer.visibility = View.VISIBLE
            binding.fabAddRecipe.visibility = View.GONE
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        private const val TAG = "PerfilFragment"
    }
}