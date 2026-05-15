package com.rozgaadi.ui.screens.profile

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel
import com.rozgaadi.fakes.FakeAuthRepository
import com.rozgaadi.fakes.FakeJobRepository
import org.junit.Rule
import org.junit.Test

class ProfileScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeAuthRepo = FakeAuthRepository()
    private val fakeJobRepo = FakeJobRepository()
    private val authViewModel = AuthViewModel(fakeAuthRepo)
    private val jobViewModel = JobViewModel(fakeJobRepo)

    @Test
    fun profileScreen_displaysUserProfile() {
        composeTestRule.setContent {
            RozGaadiTheme {
                ProfileScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onLogout = {},
                    onNavigate = {},
                    onBack = {}
                )
            }
        }

        // Verify user info is displayed
        composeTestRule.onNodeWithTag("screen_title", useUnmergedTree = true).assertExists()
        composeTestRule.onAllNodesWithText("Fake", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        
        // Verify action buttons
        composeTestRule.onAllNodesWithText("SIGN OUT", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }
}
