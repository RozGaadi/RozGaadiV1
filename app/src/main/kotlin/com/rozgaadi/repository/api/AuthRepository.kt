package com.rozgaadi.repository.api

import java.io.File

interface AuthRepository {
    val currentUserName: String
    val currentUserEmail: String
    val currentUserId: String
    val isEmailVerified: Boolean
    
    fun signup(username: String, email: String, password: String, mobile: String, onResult: (Boolean, String?) -> Unit)
    fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit)
    fun resetPassword(username: String, onResult: (Boolean, String?) -> Unit)
    fun logout()
    fun uploadAudio(file: File, onComplete: (Boolean) -> Unit)
    fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit)
    fun sendVerificationEmail()
    fun getUserProfile(userId: String, onResult: (com.rozgaadi.model.impl.User?) -> Unit)
    fun updateUserProfile(user: com.rozgaadi.model.impl.User, onComplete: (Boolean) -> Unit)
    fun updateFcmToken(token: String)
}
