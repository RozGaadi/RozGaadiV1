package com.rozgaadi.ui.screens.jobs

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

class JobScreensTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeAuthRepo = FakeAuthRepository()
    private val fakeJobRepo = FakeJobRepository()
    private val authViewModel = AuthViewModel(fakeAuthRepo)
    private val jobViewModel = JobViewModel(fakeJobRepo)

    @Test
    fun nearbyJobsScreen_displaysJobs() {
        // Setup data
        jobViewModel.nearbyJobs = listOf(
            Job(id = "1", title = "Painter", city = "Noida", laborCostPerPerson = 500.0),
            Job(id = "2", title = "Electrician", city = "Noida", laborCostPerPerson = 800.0)
        )

        composeTestRule.setContent {
            RozGaadiTheme {
                NearbyJobsScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onNavigate = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("screen_title", useUnmergedTree = true).assertExists()
        composeTestRule.onAllNodesWithText("Painter", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Electrician", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun createJobScreen_displaysForm() {
        composeTestRule.setContent {
            RozGaadiTheme {
                CreateJobScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onJobPosted = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("screen_title", useUnmergedTree = true).assertExists()
        composeTestRule.onAllNodesWithText("POST", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
    }

    @Test
    fun createJobScreen_inputsWork() {
        composeTestRule.setContent {
            RozGaadiTheme {
                CreateJobScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onJobPosted = {},
                    onBack = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("job_title_field").performTextInput("New Job")
        
        assert(jobViewModel.jobTitle == "New Job")
    }

    @Test
    fun jobDetailsScreen_displaysJobInfo() {
        val job = Job(
            id = "1", 
            title = "Plumber Needed", 
            description = "Fix a leaking pipe",
            providerName = "Shubham",
            laborCostPerPerson = 600.0
        )
        jobViewModel.selectedJob = job

        composeTestRule.setContent {
            RozGaadiTheme {
                JobDetailsScreen(
                    authViewModel = authViewModel,
                    jobViewModel = jobViewModel,
                    onBack = {}
                )
            }
        }

        composeTestRule.onAllNodesWithText("Plumber", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("pipe", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Shubham", ignoreCase = true, substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Interested", ignoreCase = true, substring = true).onFirst().assertExists()
    }
}
