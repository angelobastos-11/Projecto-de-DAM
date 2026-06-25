package com.anunciosloc.dam

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences("AnunciosLocPrefs", Context.MODE_PRIVATE)

    fun setAutenticado(autenticado: Boolean) {
        prefs.edit().putBoolean("autenticado", autenticado).apply()
    }

    fun isAutenticado(): Boolean {
        return prefs.getBoolean("autenticado", false)
    }

    fun limparSessao() {
        prefs.edit().clear().apply()
    }
}