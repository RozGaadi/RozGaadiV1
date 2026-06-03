package com.rozgaadi.repository.impl

import android.net.Uri
import com.rozgaadi.model.impl.User
import com.rozgaadi.repository.api.AuthRepository
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import java.io.File

class FirebaseAuthRepository(
    private val auth: FirebaseAuth = FirebaseAuth.getInstance(),
    private val db: FirebaseDatabase = FirebaseDatabase.getInstance(),
    private val storage: FirebaseStorage = FirebaseStorage.getInstance()
) : AuthRepository {

    override val currentUserName: String get() = auth.currentUser?.displayName ?: ""
    override val currentUserEmail: String get() = auth.currentUser?.email ?: ""
    override val currentUserId: String get() = auth.currentUser?.uid ?: ""
    override val isEmailVerified: Boolean get() = auth.currentUser?.isEmailVerified ?: false

    override fun signup(username: String, email: String, password: String, mobile: String, onResult: (Boolean, String?) -> Unit) {
        db.reference.child("usernames").child(username).get().addOnCompleteListener { task ->
            if (task.isSuccessful && task.result.exists()) {
                onResult(false, "Username already taken")
            } else {
                val sanitizedMobile = mobile.replace("\\s".toRegex(), "")
                val tenDigits = if (sanitizedMobile.length >= 10) sanitizedMobile.takeLast(10) else sanitizedMobile
                
                db.reference.child("mobiles").child(tenDigits).get().addOnCompleteListener { mobileTask ->
                    if (mobileTask.isSuccessful && mobileTask.result.exists()) {
                        onResult(false, "Mobile number already registered")
                    } else {
                        auth.createUserWithEmailAndPassword(email, password).addOnCompleteListener { authTask ->
                            if (authTask.isSuccessful) {
                                val firebaseUser = auth.currentUser
                                val userId = firebaseUser?.uid ?: ""
                                
                                // Save to indexes
                                db.reference.child("usernames").child(username).setValue(email)
                                db.reference.child("mobiles").child(tenDigits).setValue(email)
                                if (sanitizedMobile != tenDigits) {
                                    db.reference.child("mobiles").child(sanitizedMobile).setValue(email)
                                }
                                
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
        }
    }

    override fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        val input = username.trim()
        
        if (input.contains("@")) {
            performLogin(input, password, onResult)
            return
        }

        db.reference.child("usernames").child(input).get().addOnCompleteListener { task ->
            if (task.isSuccessful && task.result.exists()) {
                val email = task.result.value.toString()
                performLogin(email, password, onResult)
            } else {
                val sanitized = input.replace("\\s".toRegex(), "").replace("-", "").replace("(", "").replace(")", "")
                val tenDigits = if (sanitized.length >= 10) sanitized.takeLast(10) else sanitized
                
                db.reference.child("mobiles").child(tenDigits).get().addOnCompleteListener { mobileTask ->
                    if (mobileTask.isSuccessful && mobileTask.result.exists()) {
                        val email = mobileTask.result.value.toString()
                        performLogin(email, password, onResult)
                    } else {
                        searchUserByPhone(sanitized) { emailFound ->
                            if (emailFound != null) {
                                performLogin(emailFound, password, onResult)
                            } else {
                                onResult(false, "No account found with this username, email or phone number")
                            }
                        }
                    }
                }
            }
        }
    }

    private fun performLogin(email: String, password: String, onResult: (Boolean, String?) -> Unit) {
        auth.signInWithEmailAndPassword(email, password).addOnCompleteListener { authTask ->
            if (authTask.isSuccessful) {
                val user = auth.currentUser
                if (user?.isEmailVerified == true) {
                    val uid = user.uid
                    db.reference.child("users").child(uid).get().addOnSuccessListener { snapshot ->
                        val uName = snapshot.child("username").value?.toString() ?: ""
                        val uMobile = snapshot.child("mobileNumber").value?.toString() ?: ""
                        val uEmail = snapshot.child("email").value?.toString() ?: email
                        
                        if (uName.isNotBlank()) {
                            db.reference.child("usernames").child(uName).setValue(uEmail)
                        }
                        if (uMobile.isNotBlank()) {
                            val sanitized = uMobile.replace("\\s".toRegex(), "").replace("-", "").replace("(", "").replace(")", "")
                            val tenDigits = if (sanitized.length >= 10) sanitized.takeLast(10) else sanitized
                            db.reference.child("mobiles").child(tenDigits).setValue(uEmail)
                        }
                    }
                    onResult(true, null)
                } else {
                    onResult(false, "firstly verify the email then u can login")
                }
            } else {
                onResult(false, authTask.exception?.message)
            }
        }
    }

    private fun searchUserByPhone(sanitized: String, onFound: (String?) -> Unit) {
        val searchSuffix = if (sanitized.length >= 10) sanitized.takeLast(10) else sanitized
        db.reference.child("users").get().addOnSuccessListener { snapshot ->
            for (userSnapshot in snapshot.children) {
                val userPhone = userSnapshot.child("mobileNumber").value?.toString()?.replace("\\s".toRegex(), "")
                if (userPhone != null && userPhone.length >= 10) {
                    if (userPhone.takeLast(10) == searchSuffix) {
                        val email = userSnapshot.child("email").value?.toString()
                        if (email != null) {
                            onFound(email)
                            return@addOnSuccessListener
                        }
                    }
                }
            }
            onFound(null)
        }.addOnFailureListener { onFound(null) }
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
            onResult(snapshot.getValue(User::class.java))
        }.addOnFailureListener {
            onResult(null)
        }
    }

    override fun updateUserProfile(user: User, onComplete: (Boolean) -> Unit) {
        db.reference.child("users").child(user.id).setValue(user).addOnCompleteListener { task ->
            onComplete(task.isSuccessful)
        }
    }

    override fun updateFcmToken(token: String) {
        val uid = currentUserId
        if (uid.isNotBlank()) {
            db.reference.child("users").child(uid).child("fcmToken").setValue(token)
        }
    }
}
