package com.example.proyecto.util

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import com.example.proyecto.login_user.login_user

class SessionManager(var _context: Context) {
    var pref: SharedPreferences
    var editor: SharedPreferences.Editor
    var PRIVATE_MODE: Int = 0

    init {
        pref = _context.getSharedPreferences(PREF_NAME, PRIVATE_MODE)
        editor = pref.edit()
    }

    fun saveAuthToken(token: String?) {
        editor.putBoolean(IS_LOGIN, true)
        editor.putString(KEY_AUTH_TOKEN, token)
        editor.commit() // O apply()
    }


    val authToken: String?
        get() = pref.getString(
            KEY_AUTH_TOKEN,
            null
        )

    fun saveUserProfile(userId: Int, nombre: String?) {
        editor.putInt(KEY_USER_ID, userId)
        editor.putString(KEY_USER_NOMBRE, nombre)
        editor.commit()
    }

    val userProfile: HashMap<String?, String?>
        get() {
            val user =
                java.util.HashMap<String?, String?>()
            user.put(
                KEY_USER_ID,
                pref.getInt(KEY_USER_ID, 0)
                    .toString()
            ) // 0 como default para ID
            user.put(
                KEY_USER_NOMBRE,
                pref.getString(
                    KEY_USER_NOMBRE,
                    null
                )
            )
            return user
        }

    val userNombre: String?
        get() =// O getUserUsername()
            pref.getString(KEY_USER_NOMBRE, null)


    val userId: Int
        get() = pref.getInt(
            KEY_USER_ID,
            0
        )

    fun logoutUser() {
        editor.clear()
        editor.commit()

        val i = Intent(
            _context,
            login_user::class.java
        )
        i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
        i.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        _context.startActivity(i)
    }

    val isLoggedIn: Boolean
        get() = pref.getBoolean(IS_LOGIN, false)

    companion object {
        private const val PREF_NAME = "MiAppProyectoPref"
        private const val IS_LOGIN = "IsLoggedIn"

        const val KEY_USER_ID: String = "userId"
        const val KEY_USER_NOMBRE: String = "userNombre"

        const val KEY_AUTH_TOKEN: String = "authToken"
    }
}
