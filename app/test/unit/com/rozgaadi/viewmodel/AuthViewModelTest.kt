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

    @Test
    fun `signup with empty fields sets validation errors`() {
        viewModel.username = ""
        viewModel.email = ""
        
        viewModel.signup { }
        
        assertTrue(viewModel.validationErrors.contains("username"))
        assertTrue(viewModel.validationErrors.contains("email"))
        assertNotNull(viewModel.errorMessage)
    }

    @Test
    fun `signup with mismatched passwords sets error message`() {
        viewModel.username = "test"
        viewModel.email = "test@gmail.com"
        viewModel.mobileNumber = "1234567890"
        viewModel.password = "password123"
        viewModel.confirmPassword = "differentPassword"
        
        viewModel.signup { }
        
        assertEquals("Passwords mismatch", viewModel.errorMessage)
    }

    @Test
    fun `onFieldChanged removes error from validation errors`() {
        viewModel.username = ""
        viewModel.signup { }
        assertTrue(viewModel.validationErrors.contains("username"))
        
        viewModel.username = "new_username"
        viewModel.onFieldChanged("username")
        
        assertFalse(viewModel.validationErrors.contains("username"))
    }

    @Test
    fun `clearState resets all fields`() {
        viewModel.username = "test"
        viewModel.password = "pass"
        
        viewModel.clearState()
        
        assertEquals("", viewModel.username)
        assertEquals("", viewModel.password)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `login with valid credentials calls repository`() {
        viewModel.username = "valid_user"
        viewModel.password = "valid_pass"
        
        var completed = false
        viewModel.login { 
            completed = true
        }
        
        assertTrue(completed)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `login with empty fields sets error message`() {
        viewModel.username = ""
        viewModel.password = ""
        
        viewModel.login { }
        
        assertEquals("Fields cannot be empty", viewModel.errorMessage)
    }

    @Test
    fun `resetPassword calls repository and returns message`() {
        viewModel.username = "user_to_reset"
        
        var returnedMessage: String? = null
        viewModel.resetPassword { 
            returnedMessage = it
        }
        
        assertEquals("Reset link sent", returnedMessage)
    }

    @Test
    fun `updateProfile calls repository`() {
        var completed = false
        viewModel.updateProfile { success ->
            completed = success
        }
        
        assertTrue(completed)
    }

    @Test
    fun `login with overrides calls repository`() {
        var completed = false
        viewModel.login("user", "pass") {
            completed = true
        }
        assertTrue(completed)
    }

    @Test
    fun `fetchCurrentUserProfile updates state`() {
        viewModel.fetchCurrentUserProfile()
        assertEquals("fake@example.com", viewModel.currentUserEmail)
    }

    @Test
    fun `logout calls repository`() {
        viewModel.logout()
    }

    @Test
    fun `uploadAudio calls repository`() {
        val file = File("test.mp4")
        var completed = false
        viewModel.uploadAudio(file) { completed = it }
        assertTrue(completed)
    }

    @Test
    fun `downloadAudio calls repository`() {
        val file = File("local.mp4")
        var completed = false
        viewModel.downloadAudio(file) { completed = it }
        assertTrue(completed)
    }

    @Test
    fun `sendVerification calls repository`() {
        viewModel.sendVerification()
    }
}

class FakeAuthRepository : AuthRepository {
    override val currentUserName: String = "Fake User"
    override val currentUserEmail: String = "fake@example.com"
    override val currentUserId: String = "fake_uid"
    override val isEmailVerified: Boolean = true

    override fun signup(username: String, email: String, password: String, mobile: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, null)
    }

    override fun login(username: String, password: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, null)
    }

    override fun resetPassword(username: String, onResult: (Boolean, String?) -> Unit) {
        onResult(true, "Reset link sent")
    }

    override fun logout() {}
    override fun uploadAudio(file: File, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun downloadAudio(localFile: File, onComplete: (Boolean) -> Unit) { onComplete(true) }
    override fun sendVerificationEmail() {}
    override fun getUserProfile(userId: String, onResult: (User?) -> Unit) {
        onResult(User(id = userId, username = "Fake", email = "fake@example.com"))
    }
    override fun updateUserProfile(user: User, onComplete: (Boolean) -> Unit) {
        onComplete(true)
    }
}
