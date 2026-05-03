package com.example.myapplication.repository.impl

import android.net.Uri
import com.example.myapplication.model.impl.User
import com.example.myapplication.repository.api.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.io.File

class FirebaseAuthRepository : AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseDatabase.getInstance()
    private val storage = FirebaseStorage.getInstance()

    override val currentUserName: String get() = auth.currentUser?.displayName ?: ""
    override val currentUserEmail: String get() = auth.currentUser?.email ?: ""
    override val currentUserId: String get() = auth.currentUser?.uid ?: ""
    override val isEmailVerified: Boolean get() = auth.currentUser?.isEmailVerified ?: false

    override fun signup(username: String, email: String, password: String, mobile: String, onResult: (Boolean, String?) -> Unit) {
        db.reference.child("usernames").child(username).get().addOnCompleteListener { task ->
            if (task.isSuccessful && task.result.exists()) {
                onResult(false, "Username already taken")
            } else {
                auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { authTask ->
                    if (authTask.isSuccessful) {
                        val firebaseUser = auth.currentUser
                        val userId = firebaseUser?.uid ?: ""
                        
                        // Save to usernames index
                        db.reference.child("usernames").child(username).setValue(email)
                        
                        // Create full user profile
                        val newUser = User(
                            id = userId,
                            username = username,
                            email = email,
                            mobileNumber = mobile,
                            createdAt = System.currentTimeMillis()
                        )
                        db.reference.child("users").child(userId).setValue(newUser)
                        
                        val profileUpdates = userProfileChangeRequest { displayName = username }
                        firebaseUser?.updateProfile(profileUpdates)?.addOnCompleteListener {
                            firebaseUser.reload().addOnCompleteListener {
                                firebaseUser.sendEmailVerification()
                                onResult(true, null)
                            }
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
                        val user = auth.currentUser
                        if (user?.isEmailVerified == true) {
                            onResult(true, null)
                        } else {
                            onResult(false, "firstly verify the email then u can login")
                        }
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

    override fun getUserProfile(userId: String, onResult: (User?) -> Unit) {
        db.reference.child("users").child(userId).get().addOnSuccessListener { snapshot ->
            kotlin.concurrent.thread {
                val user = snapshot.getValue(User::class.java)
                (android.os.Handler(android.os.Looper.getMainLooper())).post {
                    onResult(user)
                }
            }
        }.addOnFailureListener {
            onResult(null)
        }
    }

    override fun updateUserProfile(user: User, onComplete: (Boolean) -> Unit) {
        db.reference.child("users").child(user.id).setValue(user).addOnCompleteListener { task ->
            onComplete(task.isSuccessful)
        }
    }
}
