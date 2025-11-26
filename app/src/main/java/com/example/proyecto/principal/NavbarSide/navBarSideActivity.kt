package com.example.proyecto.principal.NavbarSide

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.Menu
import android.view.MenuItem
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.drawerlayout.widget.DrawerLayout
import androidx.navigation.Navigation.findNavController
import androidx.navigation.ui.AppBarConfiguration
import androidx.navigation.ui.NavigationUI.navigateUp
import androidx.navigation.ui.NavigationUI.onNavDestinationSelected
import androidx.navigation.ui.NavigationUI.setupActionBarWithNavController
import androidx.navigation.ui.NavigationUI.setupWithNavController
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.bumptech.glide.request.RequestOptions
import com.example.proyecto.CargaActivity
import com.example.proyecto.R
import com.example.proyecto.databinding.ActivityNavBarSidePrincipalBinding
import com.google.android.material.navigation.NavigationView
import java.io.File

class navBarSideActivity : AppCompatActivity() {
    private var mAppBarConfiguration: AppBarConfiguration? = null
    private var binding: ActivityNavBarSidePrincipalBinding? = null
    private var drawer: DrawerLayout? = null
    private var navigationView: NavigationView? = null

    private var loggedInUsername: String? = null
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNavBarSidePrincipalBinding.inflate(getLayoutInflater())
        setContentView(binding!!.getRoot())

        setSupportActionBar(binding!!.appBarNavBarSide.toolbar)


        drawer = binding!!.drawerLayout
        navigationView = binding!!.navView

        val preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        loggedInUsername = preferences.getString(KEY_LOGGED_IN_USERNAME, null)
        displayUserInfoInNavDrawer()

        mAppBarConfiguration = AppBarConfiguration.Builder(
            R.id.nav_home,
            R.id.nav_perfil,
            R.id.nav_recipes,
            R.id.nav_config,
            R.id.nav_cerrar_sesion
        )
            .setOpenableLayout(drawer)
            .build()
        val navController = findNavController(this, R.id.nav_host_fragment_content_nav_bar_side)
        setupActionBarWithNavController(this, navController, mAppBarConfiguration!!)
        setupWithNavController(navigationView!!, navController)

        navigationView!!.setNavigationItemSelectedListener(object :
            NavigationView.OnNavigationItemSelectedListener {
            override fun onNavigationItemSelected(item: MenuItem): Boolean {
                val id = item.getItemId()
                var handled = false
                if (id == R.id.nav_cerrar_sesion) {
                    cerrarSesion()
                    handled = true
                } else {
                    handled = onNavDestinationSelected(item, navController)
                }
                if (handled) {
                    drawer!!.closeDrawers()
                }
                return handled
            }
        })
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        getMenuInflater().inflate(R.menu.nav_bar_side, menu)
        return true
    }

    override fun onSupportNavigateUp(): Boolean {
        val navController = findNavController(this, R.id.nav_host_fragment_content_nav_bar_side)
        return navigateUp(navController, mAppBarConfiguration!!)
                || super.onSupportNavigateUp()
    }

    private fun cerrarSesion() {
        val preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
        val editor = preferences.edit()

        editor.remove(KEY_LOGGED_IN_USERNAME)
        editor.remove(KEY_USER_NAME)
        editor.remove(KEY_USER_PROFILE_IMAGE_URL)
        editor.remove("is_logged_in")
        editor.apply()

        val intent = Intent(this, CargaActivity::class.java)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
        startActivity(intent)
        finish()
    }

    private fun displayUserInfoInNavDrawer() {
        val headerView = navigationView!!.getHeaderView(0)
        if (headerView == null) {
            return
        }

        val textViewName = headerView.findViewById<TextView?>(R.id.navHeaderUserName)
        val textViewUsername = headerView.findViewById<TextView?>(R.id.navHeaderUsername)
        val imageViewProfile = headerView.findViewById<ImageView?>(R.id.navHeaderUserProfileImage)

        if (textViewName == null || textViewUsername == null || imageViewProfile == null) {

            if (textViewName != null) textViewName.setText("Usuario Invitado")
            if (textViewUsername != null) textViewUsername.setText("Inicia sesión")
            if (imageViewProfile != null) imageViewProfile.setImageResource(R.mipmap.ic_launcher_round)

            return
        }

        val preferences = getSharedPreferences(PREFS_NAME, MODE_PRIVATE)

        val userNameFromPrefs: String = preferences.getString(KEY_USER_NAME, "Usuario")!!
        val profileImageUrlFromPrefs = preferences.getString(KEY_USER_PROFILE_IMAGE_URL, null)


        if (loggedInUsername != null && !loggedInUsername!!.isEmpty()) {
            textViewName.setText(userNameFromPrefs)
            textViewUsername.setText("@" + loggedInUsername)

            if (!profileImageUrlFromPrefs.isNullOrEmpty()) {
                val loadable = if (profileImageUrlFromPrefs.startsWith("http")) {
                    corregirUrlImagen(profileImageUrlFromPrefs)
                } else {
                    File(profileImageUrlFromPrefs)
                }

                Glide.with(this)
                    .load(loadable)
                    .placeholder(R.drawable.ic_profile_placeholder)
                    .error(R.drawable.user_default)
                    .apply(RequestOptions.circleCropTransform())
                    .skipMemoryCache(true)
                    .diskCacheStrategy(DiskCacheStrategy.NONE)
                    .into(imageViewProfile)
            } else {

                Glide.with(this)
                    .load(R.drawable.user_default)
                    .apply(RequestOptions.circleCropTransform())
                    .into(imageViewProfile)
            }
        } else {
            textViewName.setText("Usuario Invitado")
            textViewUsername.setText("Inicia sesión")
            Glide.with(this)
                .load(R.drawable.user)
                .apply(RequestOptions.circleCropTransform())
                .into(imageViewProfile)
        }
    }

    override fun onResume() {
        super.onResume()
        displayUserInfoInNavDrawer()
    }

    fun actualizarHeaderDelUsuario() {
        displayUserInfoInNavDrawer()
    }

    private fun corregirUrlImagen(url: String?): String? {
        if (url != null && url.contains("/api/")) {
            return url.replace("/api/", "/")
        }
        return url
    }

    companion object {
        const val PREFS_NAME: String = "MiAppPrefs"
        const val KEY_LOGGED_IN_USERNAME: String = "logged_in_username"
        const val KEY_USER_NAME: String = "user_name"
        const val KEY_USER_PROFILE_IMAGE_URL: String = "user_profile_image_url"
    }
}
