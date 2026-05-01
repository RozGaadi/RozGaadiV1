package com.example.myapplication.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.repository.AuthRepository
import java.io.File

class AuthViewModel(private val repository: AuthRepository) : ViewModel() {
    var username by mutableStateOf("")
    var email by mutableStateOf("")
    var password by mutableStateOf("")
    var confirmPassword by mutableStateOf("")
    
    var isLoading by mutableStateOf(false)
    var statusText by mutableStateOf("")
    var errorMessage by mutableStateOf<String?>(null)

    val currentUserName get() = repository.currentUserName
    val currentUserEmail get() = repository.currentUserEmail
    val currentUserId get() = repository.currentUserId
    val isEmailVerified get() = repository.isEmailVerified

    fun login(onSuccess: () -> Unit) {
        if (username.isBlank() || password.isBlank()) {
            errorMessage = "Fields cannot be empty"
            return
        }
        isLoading = true
        errorMessage = null
        repository.login(username, password) { success, error ->
            isLoading = false
            if (success) onSuccess() else errorMessage = error
        }
    }

    fun signup(onSuccess: () -> Unit) {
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

    fun resetPassword(onComplete: (String?) -> Unit) {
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

    fun logout() {
        repository.logout()
    }

    fun uploadAudio(file: File, onComplete: (Boolean) -> Unit) {
        repository.uploadAudio(file, onComplete)
    }

    fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit) {
        repository.downloadAudio(localFile, onComplete)
    }
    
    fun sendVerification() {
        repository.sendVerificationEmail()
    }
}
