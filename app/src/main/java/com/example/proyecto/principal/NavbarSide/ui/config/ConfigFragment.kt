package com.example.proyecto.principal.NavbarSide.ui.config

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatDelegate
import androidx.fragment.app.Fragment
import com.example.proyecto.R
import com.example.proyecto.databinding.FragmentConfigBinding
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ConfigFragment : Fragment() {

    private var _binding: FragmentConfigBinding? = null
    private val binding get() = _binding!!

    private val themeOptions by lazy {
        arrayOf("Claro", "Oscuro", "Automático (Sistema)")
    }
    private val themeValues by lazy {
        arrayOf(
            AppCompatDelegate.MODE_NIGHT_NO,
            AppCompatDelegate.MODE_NIGHT_YES,
            AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentConfigBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        updateThemeUI()
        setupListeners()
    }

    private fun setupListeners() {
        // SOLUCIÓN: Listener para la tarjeta de selección de tema
        binding.cardTheme.setOnClickListener {
            showThemeSelectionDialog()
        }

        binding.cardLimpiarCache.setOnClickListener {
            limpiarCache()
        }

        binding.cardAcercaDe.setOnClickListener {
            Toast.makeText(context, "Versión de la app 1.0", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showThemeSelectionDialog() {
        val currentTheme = getCurrentThemeMode()
        val checkedItem = themeValues.indexOf(currentTheme).coerceAtLeast(0)

        AlertDialog.Builder(requireContext())
            .setTitle("Seleccionar Tema")
            .setSingleChoiceItems(themeOptions, checkedItem) { dialog, which ->
                val selectedMode = themeValues[which]
                applyAndSaveTheme(selectedMode)
                dialog.dismiss()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun applyAndSaveTheme(mode: Int) {
        AppCompatDelegate.setDefaultNightMode(mode)
        saveThemePreference(mode)
        updateThemeUI()
    }

    private fun saveThemePreference(mode: Int) {
        val prefs = requireActivity().getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        prefs.edit().putInt("theme_mode", mode).apply()
    }

    private fun getCurrentThemeMode(): Int {
        val prefs = requireActivity().getSharedPreferences("theme_prefs", Context.MODE_PRIVATE)
        return prefs.getInt("theme_mode", AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM)
    }

    private fun updateThemeUI() {
        val currentMode = getCurrentThemeMode()
        val themeText = when (currentMode) {
            AppCompatDelegate.MODE_NIGHT_NO -> "Claro"
            AppCompatDelegate.MODE_NIGHT_YES -> "Oscuro"
            else -> "Automático"
        }
        binding.textViewThemeValue.text = themeText
    }

    private fun limpiarCache() {
        Toast.makeText(context, "Limpiando caché...", Toast.LENGTH_SHORT).show()
        GlobalScope.launch(Dispatchers.IO) {
            context?.cacheDir?.deleteRecursively()
            context?.codeCacheDir?.deleteRecursively()
            withContext(Dispatchers.Main) {
                Toast.makeText(context, "Caché limpiada", Toast.LENGTH_SHORT).show()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
