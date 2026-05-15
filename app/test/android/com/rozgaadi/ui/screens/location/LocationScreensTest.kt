package com.rozgaadi.ui.screens.location

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel
import com.rozgaadi.fakes.FakeAuthRepository
import com.rozgaadi.fakes.FakeJobRepository
import org.junit.Rule
import org.junit.Test

class LocationScreensTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeAuthRepo = FakeAuthRepository()
    private val fakeJobRepo = FakeJobRepository()
    private val authViewModel = AuthViewModel(fakeAuthRepo)
    private val jobViewModel = JobViewModel(fakeJobRepo)

    @Test
    fun locationCaptureScreen_displaysElements() {
        composeTestRule.setContent {
            RozGaadiTheme {
                LocationCaptureScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {},
                    onLocationCaptured = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("screen_title", useUnmergedTree = true).assertExists()
        composeTestRule.onAllNodesWithText("AUTO-DETECT", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun locationCaptureScreen_updatesManualCity() {
        composeTestRule.setContent {
            RozGaadiTheme {
                LocationCaptureScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {},
                    onLocationCaptured = {},
                    onBack = {}
                )
            }
        }

        // Find TextField by its role or generic matcher if tag/text is tricky
        composeTestRule.onAllNodes(hasSetTextAction()).onFirst().performTextInput("Bangalore")
        
        composeTestRule.onAllNodesWithText("SET LOCATION", ignoreCase = true, substring = true).onFirst().performClick()
        
        assert(jobViewModel.userCity == "Bangalore")
    }

    @Test
    fun locationCaptureScreen_showsProfileOption() {
        composeTestRule.setContent {
            RozGaadiTheme {
                LocationCaptureScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {},
                    onLocationCaptured = {},
                    onBack = {}
                )
            }
        }

        // LocationCaptureContent shows only first letter of username in top bar
        composeTestRule.onAllNodesWithText("F", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }
}
