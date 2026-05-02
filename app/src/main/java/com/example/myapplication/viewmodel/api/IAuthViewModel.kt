package com.example.myapplication.viewmodel.api

import java.io.File

interface IAuthViewModel {
    var username: String
    var email: String
    var password: String
    var confirmPassword: String
    var isLoading: Boolean
    var errorMessage: String?
    
    val currentUserName: String
    val currentUserEmail: String
    val currentUserId: String
    val isEmailVerified: Boolean

    fun login(onSuccess: () -> Unit)
    fun login(usernameOverride: String, passwordOverride: String, onSuccess: () -> Unit)
    fun signup(onSuccess: () -> Unit)
    fun resetPassword(onComplete: (String?) -> Unit)
    fun logout()
    fun uploadAudio(file: File, onComplete: (Boolean) -> Unit)
    fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit)
    fun sendVerification()
}
