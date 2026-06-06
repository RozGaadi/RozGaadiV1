package com.rozgaadi.viewmodel

import com.rozgaadi.model.impl.User
import com.rozgaadi.repository.api.AuthRepository
import com.rozgaadi.viewmodel.impl.AuthViewModel
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import java.io.File

class AuthViewModelTest {

    private lateinit var viewModel: AuthViewModel
    private lateinit var fakeRepository: FakeAuthRepository

    @Before
    fun setup() {
        fakeRepository = FakeAuthRepository()
        viewModel = AuthViewModel(fakeRepository)
    }

    // --- Login Tests ---

    @Test
    fun `login with empty fields sets error message`() {
        viewModel.username = ""
        viewModel.password = ""
        viewModel.login { }
        assertEquals("Fields cannot be empty", viewModel.errorMessage)
    }

    @Test
    fun `login with valid fields calls repository and updates state`() {
        viewModel.username = "test"
        viewModel.password = "pass"
        var success = false
        viewModel.login { success = true }
        
        assertTrue(success)
        assertFalse(viewModel.isLoading)
        assertEquals("fake_uid", viewModel.currentUserId)
    }

    @Test
    fun `login with override parameters works`() {
        var success = false
        viewModel.login("user", "pass") { success = true }
        assertTrue(success)
    }

    @Test
    fun `login handles repository failure`() {
        fakeRepository.shouldSucceed = false
        fakeRepository.errorToReturn = "Invalid credentials"
        viewModel.login("user", "pass") { }
        
        assertFalse(viewModel.isLoading)
        assertEquals("Invalid credentials", viewModel.errorMessage)
    }

    // --- Signup Tests ---

    @Test
    fun `signup validates all mandatory fields`() {
        viewModel.signup { }
        assertTrue(viewModel.validationErrors.contains("username"))
        assertTrue(viewModel.validationErrors.contains("email"))
        assertTrue(viewModel.validationErrors.contains("mobileNumber"))
        assertTrue(viewModel.validationErrors.contains("password"))
        assertTrue(viewModel.validationErrors.contains("confirmPassword"))
        assertEquals("failed to create: please provide the required details", viewModel.errorMessage)
    }

    @Test
    fun `signup checks password mismatch`() {
        viewModel.username = "u"
        viewModel.email = "e"
        viewModel.mobileNumber = "1"
        viewModel.password = "p1"
        viewModel.confirmPassword = "p2"
        
        viewModel.signup { }
        assertEquals("Passwords mismatch", viewModel.errorMessage)
    }

    @Test
    fun `signup with valid data calls repository`() {
        viewModel.username = "u"
        viewModel.email = "e"
        viewModel.mobileNumber = "123"
        viewModel.password = "p"
        viewModel.confirmPassword = "p"
        
        var success = false
        viewModel.signup { success = true }
        
        assertTrue(success)
        assertFalse(viewModel.isLoading)
    }

    @Test
    fun `signup handles repository failure`() {
        fakeRepository.shouldSucceed = false
        fakeRepository.errorToReturn = "Email exists"
        viewModel.username = "u"
        viewModel.email = "e"
        viewModel.mobileNumber = "1"
        viewModel.password = "p"
        viewModel.confirmPassword = "p"

        viewModel.signup { }
        assertEquals("Email exists", viewModel.errorMessage)
    }

    // --- Profile Tests ---

    @Test
    fun `updateProfile handles blank userId`() {
        fakeRepository.userIdToReturn = ""
        // Re-init to pick up blank ID
        viewModel = AuthViewModel(fakeRepository)
        
        var completedResult = true
        viewModel.updateProfile { completedResult = it }
        assertFalse(completedResult)
    }

    @Test
    fun `updateProfile fetches existing profile and updates`() {
        fakeRepository.userProfile = User(id = "fake_uid", username = "Old", email = "old@e.com", createdAt = 1000L)
        viewModel.mobileNumber = "999"
        viewModel.userAddress = "New York"
        
        var completed = false
        viewModel.updateProfile { completed = it }
        
        assertTrue(completed)
        assertEquals("999", viewModel.currentUserMobile)
        assertEquals("New York", viewModel.currentUserAddress)
    }

    @Test
    fun `fetchCurrentUserProfile handles user not found`() {
        fakeRepository.userProfile = null
        viewModel.fetchCurrentUserProfile()
        assertEquals("", viewModel.currentUserMobile)
    }

    // --- State Management Tests ---

    @Test
    fun `clearState resets all fields`() {
        viewModel.username = "a"
        viewModel.email = "b"
        viewModel.password = "c"
        viewModel.errorMessage = "err"
        
        viewModel.clearState()
        
        assertEquals("", viewModel.username)
        assertEquals("", viewModel.email)
        assertNull(viewModel.errorMessage)
        assertTrue(viewModel.validationErrors.isEmpty())
    }

    @Test
    fun `onFieldChanged removes validation errors and clears error message when empty`() {
        viewModel.signup { }
        assertTrue(viewModel.validationErrors.contains("username"))
        assertNotNull(viewModel.errorMessage)
        
        viewModel.onFieldChanged("username")
        assertFalse(viewModel.validationErrors.contains("username"))
        
        // Clear all
        viewModel.onFieldChanged("email")
        viewModel.onFieldChanged("mobileNumber")
        viewModel.onFieldChanged("password")
        viewModel.onFieldChanged("confirmPassword")
        
        assertTrue(viewModel.validationErrors.isEmpty())
        assertNull(viewModel.errorMessage)
    }

    // --- Password Reset and Other Repo Delegates ---

    @Test
    fun `resetPassword requires username`() {
        viewModel.username = ""
        viewModel.resetPassword { }
        assertEquals("Please enter your username", viewModel.errorMessage)
    }

    @Test
    fun `resetPassword calls repository`() {
        viewModel.username = "user"
        var msg: String? = null
        viewModel.resetPassword { msg = it }
        assertEquals("Reset link sent", msg)
    }

    @Test
    fun `logout calls repository`() {
        viewModel.logout()
        // verify called (fake can track this)
    }

    @Test
    fun `upload and download audio delegates to repository`() {
        val file = File("test")
        var success = false
        viewModel.uploadAudio(file) { success = it }
        assertTrue(success)
        
        success = false
        viewModel.downloadAudio(file) { success = it }
        assertTrue(success)
    }

    @Test
    fun `sendVerification delegates to repository`() {
        viewModel.sendVerification()
    }

    @Test
    fun `currentUserName and currentUserEmail delegate to repository`() {
        assertEquals("Fake User", viewModel.currentUserName)
        assertEquals("fake@example.com", viewModel.currentUserEmail)
    }

    @Test
    fun `isEmailVerified delegates to repository`() {
        assertTrue(viewModel.isEmailVerified)
    }
}

class FakeAuthRepository : AuthRepository {
    override var currentUserName: String = "Fake User"
    override var currentUserEmail: String = "fake@example.com"
    var userIdToReturn = "fake_uid"
    override val currentUserId: String get() = userIdToReturn
    override var isEmailVerified: Boolean = true
    
    var shouldSucceed = true
    var errorToReturn: String? = null
    var userProfile: User? = null

    override fun signup(username: String, email: String, password: String, mobile: String, onResult: (Boolean, String?) -> Unit) {
        onResult(shouldSucceed, if (shouldSucceed) null else errorToReturn)
    }

    override fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        onResult(shouldSucceed, if (shouldSucceed) null else errorToReturn)
    }

    override fun resetPassword(username: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, "Reset link sent")
    }

    override fun logout() {}
    override fun uploadAudio(file: File, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun sendVerificationEmail() {}
    
    override fun getUserProfile(userId: String, onResult: (User?) -> Unit) {
        onResult(userProfile)
    }

    override fun updateUserProfile(user: User, onComplete: (Boolean) -> Unit) {
        userProfile = user
        onComplete(true)
    }

    override fun updateFcmToken(token: String) {}
}
