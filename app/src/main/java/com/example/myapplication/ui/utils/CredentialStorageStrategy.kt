package com.example.myapplication.ui.utils

import android.content.Context
import android.content.SharedPreferences

/**
 * Strategy pattern for credential storage.
 * Allows switching between SharedPreferences, EncryptedSharedPreferences, or DataStore in the future.
 */
interface ICredentialStorage {
    fun saveCredentials(username: String, password: String)
    fun clearCredentials()
    fun getSavedUsername(): String?
    fun getSavedPassword(): String?
    fun isRememberMeEnabled(): Boolean
}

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
}

class PreferencesManager(context: Context, private val storage: ICredentialStorage = SharedPrefsCredentialStorage(context)) : ICredentialStorage by storage
