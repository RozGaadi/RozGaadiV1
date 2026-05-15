package com.rozgaadi.ui.screens.auth

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.rozgaadi.fakes.FakeAuthRepository
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.viewmodel.impl.AuthViewModel
import org.junit.Rule
import org.junit.Test

class AuthScreensTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeRepository = FakeAuthRepository()
    private val viewModel = AuthViewModel(fakeRepository)

    @Test
    fun loginScreen_displaysAllElements() {
        composeTestRule.setContent {
            RozGaadiTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {},
                    onNavigateToSignup = {},
                    onNavigateToForgot = {}
                )
            }
        }

        composeTestRule.onAllNodesWithText("Welcome", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodes(hasText("Username", ignoreCase = true, substring = true)).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("SIGN IN", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun loginScreen_showsError_whenFieldsEmpty() {
        composeTestRule.setContent {
            RozGaadiTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {},
                    onNavigateToSignup = {},
                    onNavigateToForgot = {}
                )
            }
        }

        composeTestRule.onAllNodesWithText("SIGN IN", ignoreCase = true, substring = true).onFirst().performClick()
        composeTestRule.onAllNodesWithText("empty", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun signupScreen_displaysAllElements() {
        composeTestRule.setContent {
            RozGaadiTheme {
                SignupScreen(
                    viewModel = viewModel,
                    onSignupSuccess = {},
                    onNavigateToLogin = {}
                )
            }
        }

        composeTestRule.onAllNodesWithText("Join", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithTag("username_field").assertIsDisplayed()
        composeTestRule.onNodeWithTag("email_field").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("ACCOUNT", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun loginScreen_inputsWork() {
        composeTestRule.setContent {
            RozGaadiTheme {
                LoginScreen(
                    viewModel = viewModel,
                    onLoginSuccess = {},
                    onNavigateToSignup = {},
                    onNavigateToForgot = {}
                )
            }
        }

        composeTestRule.onAllNodes(hasText("Username", ignoreCase = true, substring = true) and hasSetTextAction()).onFirst().performTextInput("myuser")
        composeTestRule.onAllNodes(hasText("Password", ignoreCase = true, substring = true) and hasSetTextAction()).onFirst().performTextInput("mypassword")
        
        assert(viewModel.username == "myuser")
        assert(viewModel.password == "mypassword")
    }

    @Test
    fun signupScreen_inputsWork() {
        composeTestRule.setContent {
            RozGaadiTheme {
                SignupScreen(
                    viewModel = viewModel,
                    onSignupSuccess = {},
                    onNavigateToLogin = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("username_field").performTextInput("newuser")
        composeTestRule.onNodeWithTag("email_field").performTextInput("new@example.com")
        
        assert(viewModel.username == "newuser")
        assert(viewModel.email == "new@example.com")
    }

    @Test
    fun forgotPasswordScreen_displaysElements() {
        composeTestRule.setContent {
            RozGaadiTheme {
                ForgotPasswordScreen(
                    viewModel = viewModel,
                    onBackToLogin = {}
                )
            }
        }

        composeTestRule.onAllNodesWithText("Password", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodes(hasText("Username", ignoreCase = true, substring = true)).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("RESET", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }
}
