package com.example.proyecto

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.lifecycleScope
import com.example.proyecto.databinding.ActivityCargaBinding
import com.example.proyecto.login_user.login_user
import com.example.proyecto.principal.NavbarSide.navBarSideActivity
import com.example.proyecto.util.AppConstants
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class CargaActivity : AppCompatActivity() {

    private lateinit var binding: ActivityCargaBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        installSplashScreen()

        super.onCreate(savedInstanceState)
        binding = ActivityCargaBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val prefs = getSharedPreferences(AppConstants.PREFS_NAME, MODE_PRIVATE)
        val isLoggedIn = prefs.getBoolean("is_logged_in", false)


        if (isLoggedIn) {
            val intent = Intent(this, navBarSideActivity::class.java)
            startActivity(intent)
            finish()
        } else {
            lifecycleScope.launch {
                for (i in 0..100) {
                    binding.carBarCarga.progress = i
                    delay(20)
                }
                val iSesion = Intent(applicationContext, login_user::class.java)
                startActivity(iSesion)
                finish()
            }
        }
    }
}
