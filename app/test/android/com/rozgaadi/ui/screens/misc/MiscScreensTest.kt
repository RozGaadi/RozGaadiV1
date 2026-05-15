package com.rozgaadi.ui.screens.misc

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.rozgaadi.ui.theme.RozGaadiTheme
import com.rozgaadi.viewmodel.impl.AuthViewModel
import com.rozgaadi.fakes.FakeAuthRepository
import org.junit.Rule
import org.junit.Test

class MiscScreensTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val fakeAuthRepo = FakeAuthRepository()
    private val authViewModel = AuthViewModel(fakeAuthRepo)

    @Test
    fun splashScreen_displaysBranding() {
        composeTestRule.setContent {
            SplashScreen(
                authViewModel = authViewModel,
                onFinished = {}
            )
        }

        composeTestRule.onNodeWithText("RozGaadi", substring = true).assertIsDisplayed()
    }
}
