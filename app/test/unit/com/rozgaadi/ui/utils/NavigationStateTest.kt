package com.rozgaadi.ui.utils

import com.rozgaadi.Screen
import org.junit.Assert.*
import org.junit.Test

class NavigationStateTest {

    @Test
    fun `initial screen is set correctly`() {
        val navState = NavigationState(Screen.Login)
        assertEquals(Screen.Login, navState.currentScreen)
    }

    @Test
    fun `navigateTo adds screen to stack`() {
        val navState = NavigationState(Screen.Login)
        navState.navigateTo(Screen.Signup)
        assertEquals(Screen.Signup, navState.currentScreen)
        assertTrue(navState.hasPrevious())
    }

    @Test
    fun `navigateTo with clearStack resets stack`() {
        val navState = NavigationState(Screen.Login)
        navState.navigateTo(Screen.Signup)
        navState.navigateTo(Screen.TalentHub, clearStack = true)
        
        assertEquals(Screen.TalentHub, navState.currentScreen)
        assertFalse(navState.hasPrevious())
    }

    @Test
    fun `navigateBack removes last screen`() {
        val navState = NavigationState(Screen.Login)
        navState.navigateTo(Screen.Signup)
        navState.navigateBack()
        
        assertEquals(Screen.Login, navState.currentScreen)
        assertFalse(navState.hasPrevious())
    }

    @Test
    fun `navigateBack does not remove root screen`() {
        val navState = NavigationState(Screen.Login)
        navState.navigateBack()
        
        assertEquals(Screen.Login, navState.currentScreen)
        assertFalse(navState.hasPrevious())
    }

    @Test
    fun `getPrevious returns correct screen`() {
        val navState = NavigationState(Screen.Login)
        navState.navigateTo(Screen.Signup)
        
        assertEquals(Screen.Login, navState.getPrevious())
    }

    @Test
    fun `getPrevious returns null if no previous screen`() {
        val navState = NavigationState(Screen.Login)
        assertNull(navState.getPrevious())
    }
}
