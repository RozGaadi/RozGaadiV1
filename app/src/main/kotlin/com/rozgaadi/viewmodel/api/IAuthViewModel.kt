package com.rozgaadi.viewmodel.api

import java.io.File

interface IAuthViewModel {
    var username: String
    var email: String
    var countryCode: String
    var mobileNumber: String
    var userAddress: String
    var userLatitude: Double?
    var userLongitude: Double?
    var addressSuggestions: List<String>
    var password: String
    var confirmPassword: String
    var isLoading: Boolean
    var isDetectingAddress: Boolean
    var errorMessage: String?
    var validationErrors: Set<String>
    
    val currentUserName: String
    val currentUserEmail: String
    val currentUserId: String
    val currentUserMobile: String
    val currentUserAddress: String
    val currentUserJoinedDate: String
    val isEmailVerified: Boolean

    fun login(onSuccess: () -> Unit)
    fun login(usernameOverride: String, passwordOverride: String, onSuccess: () -> Unit)
    fun signup(onSuccess: () -> Unit)
    fun updateProfile(onComplete: (Boolean) -> Unit)
    fun fetchCurrentUserProfile()
    fun fetchAddressSuggestions(query: String, geocoder: android.location.Geocoder)
    fun resolveAddress(address: String, geocoder: android.location.Geocoder, onResolved: () -> Unit = {})
    fun clearState()
    fun onFieldChanged(field: String)
    fun resetPassword(onComplete: (String?) -> Unit)
    fun logout()
    fun uploadAudio(file: File, onComplete: (Boolean) -> Unit)
    fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit)
    fun sendVerification()
}
