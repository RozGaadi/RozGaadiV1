package com.rozgaadi.ui.screens.hub

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.rozgaadi.model.impl.Job
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.viewmodel.impl.JobViewModel
import com.rozgaadi.fakes.FakeAuthRepository
import com.rozgaadi.fakes.FakeJobRepository
import org.junit.Rule
import org.junit.Test

class RoleSelectionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeAuthRepo = FakeAuthRepository()
    private val fakeJobRepo = FakeJobRepository()
    private val authViewModel = AuthViewModel(fakeAuthRepo)
    private val jobViewModel = JobViewModel(fakeJobRepo)

    @Test
    fun roleSelectionScreen_displaysGreetingAndUser() {
        composeTestRule.setContent {
            RozGaadiTheme {
                RoleSelectionScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {}
                )
            }
        }

        // Verify greeting and user name
        composeTestRule.onNodeWithText("Fake User", substring = true).assertIsDisplayed()
        
        // Verify main sections
        composeTestRule.onNodeWithText("Goal", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Earn", substring = true).assertIsDisplayed()
        composeTestRule.onNodeWithText("Hire", substring = true).assertIsDisplayed()
    }

    @Test
    fun roleSelectionScreen_showsBadges_whenNewUpdatesExist() {
        // Simulate new updates
        jobViewModel.nearbyJobs = listOf(Job(id = "1"))
        jobViewModel.seenNearbyJobsCount = 0 // New job available
        
        jobViewModel.pendingApplicationsCount = 2
        jobViewModel.seenHiringInterestsCount = 0 // 2 new interests
        
        composeTestRule.setContent {
            RozGaadiTheme {
                RoleSelectionScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {}
                )
            }
        }

        // Check if badges are shown. Use onAllNodes because counts like '1' are common
        composeTestRule.onAllNodesWithText("1", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("2", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }
}
