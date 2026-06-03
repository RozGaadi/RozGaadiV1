package com.rozgaadi.repository

import android.text.TextUtils
import com.google.android.gms.tasks.OnCompleteListener
import com.google.android.gms.tasks.OnFailureListener
import com.google.android.gms.tasks.OnSuccessListener
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.AuthResult
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FileDownloadTask
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageReference
import com.google.firebase.storage.UploadTask
import com.rozgaadi.model.impl.User
import com.rozgaadi.repository.impl.FirebaseAuthRepository
import io.mockk.*
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

class FirebaseAuthRepositoryTest {

    private lateinit var repository: FirebaseAuthRepository
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseDatabase
    private lateinit var storage: FirebaseStorage
    private lateinit var dbRef: DatabaseReference
    
    // Node-specific mocks to prevent verification confusion
    private lateinit var usernamesRef: DatabaseReference
    private lateinit var mobilesRef: DatabaseReference
    private lateinit var usersRef: DatabaseReference
    
    // Individual child mocks to ensure unique verification chains
    private lateinit var usernameChildRef: DatabaseReference
    private lateinit var mobileChildRef: DatabaseReference
    private lateinit var userChildRef: DatabaseReference
    
    // Leaf mocks for deeper chains (like fcmToken)
    private lateinit var leafRef: DatabaseReference

    @Before
    fun setup() {
        mockkStatic(TextUtils::class)
        every { TextUtils.isEmpty(any()) } answers {
            val s = it.invocation.args[0] as CharSequence?
            s == null || s.isEmpty()
        }

        auth = mockk(relaxed = true)
        db = mockk(relaxed = true)
        storage = mockk(relaxed = true)
        
        dbRef = mockk(relaxed = true)
        usernamesRef = mockk(relaxed = true)
        mobilesRef = mockk(relaxed = true)
        usersRef = mockk(relaxed = true)
        
        usernameChildRef = mockk(relaxed = true)
        mobileChildRef = mockk(relaxed = true)
        userChildRef = mockk(relaxed = true)
        leafRef = mockk(relaxed = true)
        
        every { db.reference } returns dbRef
        
        // Setup a clear hierarchy
        every { dbRef.child("usernames") } returns usernamesRef
        every { dbRef.child("mobiles") } returns mobilesRef
        every { dbRef.child("users") } returns usersRef
        
        // Each node returns its own distinct child mock
        every { usernamesRef.child(any()) } returns usernameChildRef
        every { mobilesRef.child(any()) } returns mobileChildRef
        every { usersRef.child(any()) } returns userChildRef
        
        // Leaf nodes for specific paths
        every { usernameChildRef.child(any()) } returns leafRef
        every { mobileChildRef.child(any()) } returns leafRef
        every { userChildRef.child(any()) } returns leafRef
        
        // Flexible leaf chaining
        every { leafRef.child(any()) } returns leafRef
        
        repository = FirebaseAuthRepository(auth, db, storage)
    }

    // Helper to mock Task completion
    private fun <T> mockTask(result: T?, isSuccessful: Boolean = true, exception: Exception? = null): Task<T> {
        val task = mockk<Task<T>>()
        every { task.isSuccessful } returns isSuccessful
        every { task.result } returns result
        every { task.exception } returns exception
        
        // Mock addOnCompleteListener
        val completeListenerSlot = slot<OnCompleteListener<T>>()
        every { task.addOnCompleteListener(capture(completeListenerSlot)) } answers {
            completeListenerSlot.captured.onComplete(task)
            task
        }
        
        // Mock addOnSuccessListener
        val successListenerSlot = slot<OnSuccessListener<in T>>()
        every { task.addOnSuccessListener(capture(successListenerSlot)) } answers {
            if (isSuccessful) successListenerSlot.captured.onSuccess(result as T)
            task
        }

        // Mock addOnFailureListener
        val failureListenerSlot = slot<OnFailureListener>()
        every { task.addOnFailureListener(capture(failureListenerSlot)) } answers {
            if (!isSuccessful && exception != null) failureListenerSlot.captured.onFailure(exception)
            task
        }
        
        return task
    }

    @Test
    fun `basic properties delegate to currentUser`() {
        val user = mockk<FirebaseUser>()
        every { auth.currentUser } returns user
        every { user.displayName } returns "Name"
        every { user.email } returns "email@test.com"
        every { user.uid } returns "uid123"
        every { user.isEmailVerified } returns true

        assertEquals("Name", repository.currentUserName)
        assertEquals("email@test.com", repository.currentUserEmail)
        assertEquals("uid123", repository.currentUserId)
        assertTrue(repository.isEmailVerified)
    }

    @Test
    fun `basic properties handle null user`() {
        every { auth.currentUser } returns null
        assertEquals("", repository.currentUserName)
        assertEquals("", repository.currentUserEmail)
        assertEquals("", repository.currentUserId)
        assertFalse(repository.isEmailVerified)
    }

    @Test
    fun `signup fails if username exists`() {
        val snapshot = mockk<DataSnapshot>()
        every { snapshot.exists() } returns true
        every { usernameChildRef.get() } returns mockTask(snapshot)

        var success = true
        var msg: String? = null
        repository.signup("user1", "e", "p", "m") { s, m -> success = s; msg = m }

        assertFalse(success)
        assertEquals("Username already taken", msg)
        verify { usernamesRef.child("user1") }
    }

    @Test
    fun `signup fails if mobile exists`() {
        val userNotExists = mockk<DataSnapshot> { every { exists() } returns false }
        val mobileExists = mockk<DataSnapshot> { every { exists() } returns true }
        
        every { usernameChildRef.get() } returns mockTask(userNotExists)
        every { mobileChildRef.get() } returns mockTask(mobileExists)

        var success = true
        var msg: String? = null
        repository.signup("user1", "e", "p", "91 1234567890") { s, m -> success = s; msg = m }

        assertFalse(success)
        assertEquals("Mobile number already registered", msg)
    }

    @Test
    fun `signup succeeds and creates user profile`() {
        // Validation checks pass
        every { usernameChildRef.get() } returns mockTask(mockk<DataSnapshot> { every { exists() } returns false })
        every { mobileChildRef.get() } returns mockTask(mockk<DataSnapshot> { every { exists() } returns false })
        
        val authResult = mockk<AuthResult>()
        val firebaseUser = mockk<FirebaseUser>(relaxed = true)
        every { authResult.user } returns firebaseUser
        every { auth.currentUser } returns firebaseUser
        every { firebaseUser.uid } returns "new_uid"
        
        every { auth.createUserWithEmailAndPassword(any(), any()) } returns mockTask(authResult)
        every { firebaseUser.updateProfile(any()) } returns mockTask(null)
        every { firebaseUser.reload() } returns mockTask(null)

        var success = false
        repository.signup("user1", "email@test.com", "pass", "9988776655") { s, _ -> success = s }

        assertTrue(success)
        // Verify index creation
        verify { usernameChildRef.setValue("email@test.com") }
        verify { mobileChildRef.setValue("email@test.com") }
        
        // Verify profile creation
        verify { userChildRef.setValue(any()) }
        verify { firebaseUser.sendEmailVerification() }
    }

    @Test
    fun `login with email calls signInWithEmailAndPassword`() {
        val authResult = mockk<AuthResult>()
        val user = mockk<FirebaseUser>(relaxed = true) { 
            every { isEmailVerified } returns true 
            every { uid } returns "uid123"
        }
        every { auth.currentUser } returns user
        every { auth.signInWithEmailAndPassword("e@e.com", "p") } returns mockTask(authResult)
        
        // Mock user details fetch in performLogin
        every { userChildRef.get() } returns mockTask(mockk(relaxed = true))

        var success = false
        repository.login("e@e.com", "p") { s, _ -> success = s }
        assertTrue(success)
        verify { auth.signInWithEmailAndPassword("e@e.com", "p") }
    }

    @Test
    fun `login with username searches email first`() {
        val userSnap = mockk<DataSnapshot>()
        every { userSnap.exists() } returns true
        every { userSnap.value } returns "found@email.com"
        every { usernameChildRef.get() } returns mockTask(userSnap)
        
        every { auth.signInWithEmailAndPassword("found@email.com", "p") } returns mockTask(mockk())
        // Mock profile fetch inside performLogin
        every { userChildRef.get() } returns mockTask(mockk(relaxed = true))

        repository.login("user1", "p") { _, _ -> }
        verify { auth.signInWithEmailAndPassword("found@email.com", "p") }
    }

    @Test
    fun `login with phone searches mobiles index`() {
        // Username check fails
        every { usernameChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        
        // Mobile check succeeds
        val mobileSnap = mockk<DataSnapshot>()
        every { mobileSnap.exists() } returns true
        every { mobileSnap.value } returns "phone@email.com"
        every { mobileChildRef.get() } returns mockTask(mobileSnap)
        
        every { auth.signInWithEmailAndPassword("phone@email.com", "p") } returns mockTask(mockk())
        // Mock profile fetch
        every { userChildRef.get() } returns mockTask(mockk(relaxed = true))

        repository.login("1234567890", "p") { _, _ -> }
        verify { auth.signInWithEmailAndPassword("phone@email.com", "p") }
    }

    @Test
    fun `searchUserByPhone iterates over all users as fallback`() {
        // Direct checks fail
        every { usernameChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        every { mobileChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        
        val usersSnap = mockk<DataSnapshot>()
        val user1 = mockk<DataSnapshot>()
        every { user1.child("mobileNumber").value } returns "9988776655"
        every { user1.child("email").value } returns "fallback@test.com"
        every { usersSnap.children } returns listOf(user1)
        
        every { usersRef.get() } returns mockTask(usersSnap)
        every { auth.signInWithEmailAndPassword("fallback@test.com", "p") } returns mockTask(mockk())
        // Mock profile fetch
        every { userChildRef.get() } returns mockTask(mockk(relaxed = true))

        repository.login("9988776655", "p") { _, _ -> }
        verify { auth.signInWithEmailAndPassword("fallback@test.com", "p") }
    }

    @Test
    fun `performLogin fails if email not verified`() {
        val user = mockk<FirebaseUser> { 
            every { isEmailVerified } returns false 
            every { uid } returns "uid"
        }
        every { auth.currentUser } returns user
        every { auth.signInWithEmailAndPassword(any(), any()) } returns mockTask(mockk())

        var msg: String? = null
        repository.login("e@e.com", "p") { _, m -> msg = m }
        assertEquals("firstly verify the email then u can login", msg)
    }

    @Test
    fun `resetPassword sends email if username found`() {
        val snap = mockk<DataSnapshot> {
            every { exists() } returns true
            every { value } returns "reset@test.com"
        }
        every { usernameChildRef.get() } returns mockTask(snap)
        every { auth.sendPasswordResetEmail("reset@test.com") } returns mockTask(null)

        var success = false
        repository.resetPassword("user1") { s, _ -> success = s }
        assertTrue(success)
    }

    @Test
    fun `logout and verification delegate`() {
        repository.logout()
        verify { auth.signOut() }
        
        val user = mockk<FirebaseUser>(relaxed = true)
        every { auth.currentUser } returns user
        repository.sendVerificationEmail()
        verify { user.sendEmailVerification() }
    }

//    @Test
//    fun `uploadAudio and downloadAudio call storage`() {
//        val user = mockk<FirebaseUser> { every { uid } returns "uid1" }
//        every { auth.currentUser } returns user
//
//        val storageRef = mockk<StorageReference>(relaxed = true)
//        val fileRef = mockk<StorageReference>(relaxed = true)
//        every { storage.reference } returns storageRef
//        every { storageRef.child(any()) } returns fileRef
//
//        val file = File("test.mp4")
//
//        val uploadTask = mockk<UploadTask>(relaxed = true)
//        val uploadListenerSlot = slot<OnCompleteListener<UploadTask.TaskSnapshot>>()
//        every { uploadTask.addOnCompleteListener(capture(uploadListenerSlot)) } answers {
//            every { uploadTask.isSuccessful } returns true
//            uploadListenerSlot.captured.onComplete(uploadTask)
//            uploadTask
//        }
//        every { fileRef.putFile(any()) } returns uploadTask
//
//        repository.uploadAudio(file) {}
//        verify { storageRef.child("users/uid1/welcome_audio.mp4") }
//
//        val downloadTask = mockk<FileDownloadTask>(relaxed = true)
//        val downloadListenerSlot = slot<OnCompleteListener<FileDownloadTask.TaskSnapshot>>()
//        every { downloadTask.addOnCompleteListener(capture(downloadListenerSlot)) } answers {
//            every { downloadTask.isSuccessful } returns true
//            downloadListenerSlot.captured.onComplete(downloadTask)
//            downloadTask
//        }
//        every { fileRef.getFile(file) } returns downloadTask
//        repository.downloadAudio(file) {}
//        verify { storageRef.child("users/uid1/welcome_audio.mp4") }
//    }

    @Test
    fun `profile methods use database`() {
        val user = User(id = "u1")
        val snap = mockk<DataSnapshot> { every { getValue(User::class.java) } returns user }
        every { userChildRef.get() } returns mockTask(snap)
        
        repository.getUserProfile("u1") { assertEquals(user, it) }
        
        every { userChildRef.setValue(any()) } returns mockTask(null)
        repository.updateUserProfile(user) { assertTrue(it) }
    }

    @Test
    fun `signup with long mobile number saves to both indexes`() {
        every { usernameChildRef.get() } returns mockTask(mockk<DataSnapshot> { every { exists() } returns false })
        every { mobileChildRef.get() } returns mockTask(mockk<DataSnapshot> { every { exists() } returns false })
        
        val authResult = mockk<AuthResult> { every { user } returns mockk(relaxed = true) { every { uid } returns "uid" } }
        every { auth.createUserWithEmailAndPassword(any(), any()) } returns mockTask(authResult)

        repository.signup("u", "e", "p", "+91 1234567890") { _, _ -> }
        
        // Verify both 10-digit and full sanitized number are indexed
        verify { mobilesRef.child("1234567890") }
        verify { mobilesRef.child("+911234567890") }
        verify(exactly = 2) { mobileChildRef.setValue("e") }
    }

    @Test
    fun `signup handles authentication failure`() {
        every { usernameChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        every { mobileChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        every { auth.createUserWithEmailAndPassword(any(), any()) } returns mockTask(null, false, Exception("Auth failed"))

        var msg: String? = null
        repository.signup("u", "e", "p", "m") { _, m -> msg = m }
        assertEquals("Auth failed", msg)
    }

    @Test
    fun `login with non-existent username and failing phone search`() {
        every { usernameChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        every { mobileChildRef.get() } returns mockTask(mockk { every { exists() } returns false })
        every { usersRef.get() } returns mockTask(mockk { every { children } returns emptyList() })
        
        var msg: String? = null
        repository.login("unknown", "p") { _, m -> msg = m }
        assertEquals("No account found with this username, email or phone number", msg)
    }

    @Test
    fun `performLogin updates indices on success`() {
        val user = mockk<FirebaseUser>(relaxed = true) { 
            every { isEmailVerified } returns true 
            every { uid } returns "uid123"
        }
        every { auth.currentUser } returns user
        every { auth.signInWithEmailAndPassword(any(), any()) } returns mockTask(mockk())
        
        val userSnap = mockk<DataSnapshot>(relaxed = true)
        every { userSnap.child("username").value } returns "new_user"
        every { userSnap.child("mobileNumber").value } returns "(123) 456-7890"
        every { userSnap.child("email").value } returns "new@email.com"
        every { userChildRef.get() } returns mockTask(userSnap)

        repository.login("old@email.com", "p") { _, _ -> }
        
        verify { usernameChildRef.setValue("new@email.com") }
        verify { mobileChildRef.setValue("new@email.com") }
    }

//    @Test
//    fun `updateFcmToken updates database`() {
//        val user = mockk<FirebaseUser> { every { uid } returns "uid1" }
//        every { auth.currentUser } returns user
//
//        repository.updateFcmToken("token123")
//        verify { userChildRef.child("fcmToken").setValue("token123") }
//    }
}
