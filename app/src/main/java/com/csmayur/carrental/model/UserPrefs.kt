package com.csmayur.carrental.model


import android.content.Context
import android.content.SharedPreferences

object UserPrefs {

    private const val PREF_NAME = "car_rental_prefs"
    private const val KEY_EMAIL = "user_email"

    private fun getPrefs(context: Context): SharedPreferences {
        return context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
    }

    fun saveEmail(context: Context, email: String) {
        getPrefs(context).edit().putString(KEY_EMAIL, email).apply()
    }

    fun getEmail(context: Context): String {
        return getPrefs(context).getString(KEY_EMAIL, "") ?: ""
    }

    fun clear(context: Context) {
        getPrefs(context).edit().clear().apply()
    }
}
