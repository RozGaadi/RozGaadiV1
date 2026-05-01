package com.example.myapplication.repository

import android.net.Uri
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.io.File

interface AuthRepository {
    val currentUserName: String
    val currentUserEmail: String
    val currentUserId: String
    val isEmailVerified: Boolean
    
    fun signup(username: String, email: String, password: String, onResult: (Boolean, String?) -> Unit)
    fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit)
    fun resetPassword(username: String, onResult: (Boolean, String?) -> Unit)
    fun logout()
    fun uploadAudio(file: File, onComplete: (Boolean) -> Unit)
    fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit)
    fun sendVerificationEmail()
}

class FirebaseAuthRepository : AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()
    private val storage = FirebaseStorage.getInstance()

    override val currentUserName: String get() = auth.currentUser?.displayName ?: ""
    override val currentUserEmail: String get() = auth.currentUser?.email ?: ""
    override val currentUserId: String get() = auth.currentUser?.uid ?: ""
    override val isEmailVerified: Boolean get() = auth.currentUser?.isEmailVerified ?: false

    override fun signup(username: String, email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        db.reference.child("usernames").child(username).get().addOnCompleteListener { task ->
            if (task.isSuccessful && task.result.exists()) {
                onResult(false, "Username already taken")
            } else {
                auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        val user = auth.currentUser
                        db.reference.child("usernames").child(username).setValue(email)
                        val profileUpdates = userProfileChangeRequest { displayName = username }
                        user?.updateProfile(profileUpdates)?.addOnCompleteListener {
                            user.sendEmailVerification()
                            onResult(true, null)
                        }
                    } else {
                        onResult(false, authTask.exception?.message)
                    }
                }
            }
        }
    }

    override fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        db.reference.child("usernames").child(username).get().addOnCompleteListener { task ->
            if (task.isSuccessful && task.result.exists()) {
                val email = task.result.value.toString()
                auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        onResult(true, null)
                    } else {
                        onResult(false, authTask.exception?.message)
                    }
                }
            } else {
                onResult(false, "Username not found")
            }
        }
    }

    override fun resetPassword(username: String, onResult: (Boolean, String?) -> Unit) {
        db.reference.child("usernames").child(username).get().addOnCompleteListener { task ->
            if (task.isSuccessful && task.result.exists()) {
                auth.sendPasswordResetEmail(task.result.value.toString()).addOnCompleteListener { resetTask ->
                    onResult(resetTask.isSuccessful, resetTask.exception?.message ?: "Reset link sent")
                }
            } else {
                onResult(false, "Username not found")
            }
        }
    }

    override fun logout() {
        auth.signOut()
    }

    override fun uploadAudio(file: File, onComplete: (Boolean) -> Unit) {
        val user = auth.currentUser ?: return
        val ref = storage.reference.child("users/${user.uid}/welcome_audio.mp4")
        ref.putFile(Uri.fromFile(file)).addOnCompleteListener { task -> onComplete(task.isSuccessful) }
    }

    override fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit) {
        val user = auth.currentUser ?: return
        val ref = storage.reference.child("users/${user.uid}/welcome_audio.mp4")
        ref.getFile(localFile).addOnCompleteListener { task -> onComplete(task.isSuccessful) }
    }

    override fun sendVerificationEmail() {
        auth.currentUser?.sendEmailVerification()
    }
}
