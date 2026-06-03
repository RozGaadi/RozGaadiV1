package com.rozgaadi.ui.utils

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
    fun saveUserCity(city: String)
    fun getUserCity(): String?
    fun saveUserCoordinates(lat: Double, lon: Double)
    fun getUserLatitude(): Double?
    fun getUserLongitude(): Double?
}
