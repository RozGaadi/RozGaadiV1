package com.rozgaadi.ui.screens.hub

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel
import com.rozgaadi.fakes.FakeAuthRepository
import com.rozgaadi.fakes.FakeJobRepository
import org.junit.Rule
import org.junit.Test

class HubScreensTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeAuthRepo = FakeAuthRepository()
    private val fakeJobRepo = FakeJobRepository()
    private val authViewModel = AuthViewModel(fakeAuthRepo)
    private val jobViewModel = JobViewModel(fakeJobRepo)

    @Test
    fun talentHub_displaysApplications() {
        composeTestRule.setContent {
            RozGaadiTheme {
                TalentHub(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onAllNodesWithTag("screen_title", useUnmergedTree = true).onFirst().assertExists()
        composeTestRule.onAllNodesWithText("Earn", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun recruitHub_displaysMyJobs() {
        composeTestRule.setContent {
            RozGaadiTheme {
                RecruitHub(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onAllNodesWithTag("screen_title", useUnmergedTree = true).onFirst().assertExists()
        composeTestRule.onAllNodesWithText("POST", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }
}
