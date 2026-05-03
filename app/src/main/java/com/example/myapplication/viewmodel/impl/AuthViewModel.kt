package com.example.myapplication.viewmodel.impl

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.myapplication.model.impl.User
import com.example.myapplication.repository.api.AuthRepository
import com.example.myapplication.viewmodel.api.IAuthViewModel
import java.io.File

class AuthViewModel(private val repository: AuthRepository) : ViewModel(), IAuthViewModel {
    override var username by mutableStateOf("")
    override var email by mutableStateOf("")
    override var countryCode by mutableStateOf("+91")
    override var mobileNumber by mutableStateOf("")
    override var userAddress by mutableStateOf("")
    override var password by mutableStateOf("")
    override var confirmPassword by mutableStateOf("")
    
    override var isLoading by mutableStateOf(false)
    override var isDetectingAddress by mutableStateOf(false)
    override var errorMessage by mutableStateOf<String?>(null)
    override var validationErrors by mutableStateOf<Set<String>>(emptySet())

    private var _userId by mutableStateOf("")
    override val currentUserId: String get() = _userId.ifBlank { repository.currentUserId }
    
    override val currentUserName: String get() = repository.currentUserName
    override val currentUserEmail: String get() = repository.currentUserEmail
    override var currentUserMobile by mutableStateOf("")
    override var currentUserAddress by mutableStateOf("")
    override var currentUserJoinedDate by mutableStateOf("")
    override val isEmailVerified: Boolean get() = repository.isEmailVerified

    init {
        _userId = repository.currentUserId
        if (_userId.isNotBlank()) {
            fetchCurrentUserProfile()
        }
    }

    override fun login(onSuccess: () -> Unit) {
        login(username, password, onSuccess)
    }

    override fun login(usernameOverride: String, passwordOverride: String, onSuccess: () -> Unit) {
        android.util.Log.d("AuthViewModel", "Login initiated for: $usernameOverride")
        if (usernameOverride.isBlank() || passwordOverride.isBlank()) {
            errorMessage = "Fields cannot be empty"
            return
        }
        isLoading = true
        errorMessage = null
        repository.login(usernameOverride, passwordOverride) { success, error ->
            android.util.Log.d("AuthViewModel", "Login result received: success=$success, error=$error")
            isLoading = false
            if (success) {
                _userId = repository.currentUserId
                fetchCurrentUserProfile()
                onSuccess()
            } else {
                errorMessage = error
            }
        }
    }

    private fun validateSignup(): Boolean {
        val errors = mutableSetOf<String>()
        if (username.isBlank()) errors.add("username")
        if (email.isBlank()) errors.add("email")
        if (mobileNumber.isBlank()) errors.add("mobileNumber")
        if (password.isBlank()) errors.add("password")
        if (confirmPassword.isBlank()) errors.add("confirmPassword")
        validationErrors = errors
        return errors.isEmpty()
    }

    override fun signup(onSuccess: () -> Unit) {
        if (!validateSignup()) {
            errorMessage = "failed to create: please provide the required details"
            return
        }
        if (password != confirmPassword) {
            errorMessage = "Passwords mismatch"
            return
        }
        isLoading = true
        errorMessage = null
        val fullMobile = "${countryCode} ${mobileNumber}"
        repository.signup(username, email, password, fullMobile) { success, error ->
            isLoading = false
            if (success) onSuccess() else errorMessage = error
        }
    }

    override fun updateProfile(onComplete: (Boolean) -> Unit) {
        val uid = currentUserId
        if (uid.isBlank()) {
            onComplete(false)
            return
        }
        isLoading = true
        val updatedUser = User(
            id = uid,
            username = currentUserName,
            email = currentUserEmail,
            mobileNumber = mobileNumber, // uses the mutable state for editing
            address = userAddress, // uses the mutable state for editing
            createdAt = System.currentTimeMillis() // This should ideally be preserved, but let's simplify for now
        )
        // Note: For real app, fetch existing User first to preserve createdAt
        repository.getUserProfile(uid) { existing ->
            if (existing != null) {
                updatedUser.createdAt = existing.createdAt
                updatedUser.username = existing.username // Keep original username
                updatedUser.email = existing.email // Keep original email
            }
            repository.updateUserProfile(updatedUser) { success ->
                isLoading = false
                if (success) fetchCurrentUserProfile()
                onComplete(success)
            }
        }
    }

    override fun fetchCurrentUserProfile() {
        val uid = currentUserId
        if (uid.isNotBlank()) {
            repository.getUserProfile(uid) { user ->
                if (user != null) {
                    currentUserMobile = user.mobileNumber
                    currentUserAddress = user.address
                    currentUserJoinedDate = user.getFormattedRegistrationDate()
                    // Initialize edit fields
                    mobileNumber = user.mobileNumber
                    userAddress = user.address
                }
            }
        }
    }

    override fun clearState() {
        username = ""
        email = ""
        mobileNumber = ""
        userAddress = ""
        password = ""
        confirmPassword = ""
        errorMessage = null
        validationErrors = emptySet()
    }

    override fun onFieldChanged(field: String) {
        if (validationErrors.contains(field)) {
            validationErrors = validationErrors.toMutableSet().apply { remove(field) }
        }
        if (validationErrors.isEmpty()) {
            errorMessage = null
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
