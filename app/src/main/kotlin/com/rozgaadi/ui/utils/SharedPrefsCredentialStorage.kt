package com.rozgaadi.ui.utils

import android.content.Context
import android.content.SharedPreferences

class SharedPrefsCredentialStorage(context: Context) : ICredentialStorage {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("RozGaadiSecurePrefs", Context.MODE_PRIVATE)

    override fun saveCredentials(username: String, password: String) {
        prefs.edit().apply {
            putString("u_name", username)
            putString("u_pass", password)
            putBoolean("rem_me", true)
            apply()
        }
    }

    override fun clearCredentials() {
        prefs.edit().apply {
            remove("u_name")
            remove("u_pass")
            putBoolean("rem_me", false)
            apply()
        }
    }

    override fun getSavedUsername(): String? = prefs.getString("u_name", null)
    override fun getSavedPassword(): String? = prefs.getString("u_pass", null)
    override fun isRememberMeEnabled(): Boolean = prefs.getBoolean("rem_me", false)

    override fun saveUserCity(city: String) {
        prefs.edit().putString("u_city", city).apply()
    }

    override fun getUserCity(): String? = prefs.getString("u_city", null)

    override fun saveUserCoordinates(lat: Double, lon: Double) {
        prefs.edit().apply {
            putLong("u_lat", java.lang.Double.doubleToRawLongBits(lat))
            putLong("u_lon", java.lang.Double.doubleToRawLongBits(lon))
            apply()
        }
    }

    override fun getUserLatitude(): Double? {
        if (!prefs.contains("u_lat")) return null
        return java.lang.Double.longBitsToDouble(prefs.getLong("u_lat", 0L))
    }

    override fun getUserLongitude(): Double? {
        if (!prefs.contains("u_lon")) return null
        return java.lang.Double.longBitsToDouble(prefs.getLong("u_lon", 0L))
    }
}
