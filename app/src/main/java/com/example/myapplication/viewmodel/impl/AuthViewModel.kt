package com.example.myapplication.viewmodel.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.repository.api.AuthRepository
import com.example.myapplication.viewmodel.api.IAuthViewModel
import java.io.File

class AuthViewModel(private val repository: AuthRepository) : ViewModel(), IAuthViewModel {
    override var username by mutableStateOf("")
    override var email by mutableStateOf("")
    override var password by mutableStateOf("")
    override var confirmPassword by mutableStateOf("")
    
    override var isLoading by mutableStateOf(false)
    override var errorMessage by mutableStateOf<String?>(null)

    override val currentUserName: String get() = repository.currentUserName
    override val currentUserEmail: String get() = repository.currentUserEmail
    override val currentUserId: String get() = repository.currentUserId
    override val isEmailVerified: Boolean get() = repository.isEmailVerified

    override fun login(onSuccess: () -> Unit) {
        login(username, password, onSuccess)
    }

    override fun login(usernameOverride: String, passwordOverride: String, onSuccess: () -> Unit) {
        if (usernameOverride.isBlank() || passwordOverride.isBlank()) {
            errorMessage = "Fields cannot be empty"
            return
        }
        isLoading = true
        errorMessage = null
        repository.login(usernameOverride, passwordOverride) { success, error ->
            isLoading = false
            if (success) onSuccess() else errorMessage = error
        }
    }

    override fun signup(onSuccess: () -> Unit) {
        if (username.isBlank() || email.isBlank() || password.isBlank()) {
            errorMessage = "Fields cannot be empty"
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Passwords mismatch"
            return
        }
        isLoading = true
        errorMessage = null
        repository.signup(username, email, password) { success, error ->
            isLoading = false
            if (success) onSuccess() else errorMessage = error
        }
    }

    override fun resetPassword(onComplete: (String?) -> Unit) {
        if (username.isBlank()) {
            errorMessage = "Please enter your username"
            return
        }
        isLoading = true
        repository.resetPassword(username) { success, message ->
            isLoading = false
            onComplete(message)
        }
    }

    override fun logout() {
        repository.logout()
    }

    override fun uploadAudio(file: File, onComplete: (Boolean) -> Unit) {
        repository.uploadAudio(file, onComplete)
    }

    override fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit) {
        repository.downloadAudio(localFile, onComplete)
    }
    
    override fun sendVerification() {
        repository.sendVerificationEmail()
    }
}
