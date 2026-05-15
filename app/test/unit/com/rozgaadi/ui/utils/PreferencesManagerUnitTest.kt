package com.rozgaadi.ui.utils

import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.*
import org.junit.Test

class PreferencesManagerUnitTest {

    private val mockStorage = mockk<ICredentialStorage>(relaxed = true)
    private val preferencesManager = PreferencesManager(mockk(), mockStorage)

    @Test
    fun `saveCredentials delegates to storage`() {
        preferencesManager.saveCredentials("user", "pass")
        verify { mockStorage.saveCredentials("user", "pass") }
    }

    @Test
    fun `clearCredentials delegates to storage`() {
        preferencesManager.clearCredentials()
        verify { mockStorage.clearCredentials() }
    }

    @Test
    fun `getSavedUsername delegates to storage`() {
        every { mockStorage.getSavedUsername() } returns "user"
        assertEquals("user", preferencesManager.getSavedUsername())
    }

    @Test
    fun `getSavedPassword delegates to storage`() {
        every { mockStorage.getSavedPassword() } returns "pass"
        assertEquals("pass", preferencesManager.getSavedPassword())
    }

    @Test
    fun `isRememberMeEnabled delegates to storage`() {
        every { mockStorage.isRememberMeEnabled() } returns true
        assertTrue(preferencesManager.isRememberMeEnabled())
    }

    @Test
    fun `saveUserCity delegates to storage`() {
        preferencesManager.saveUserCity("City")
        verify { mockStorage.saveUserCity("City") }
    }

    @Test
    fun `getUserCity delegates to storage`() {
        every { mockStorage.getUserCity() } returns "City"
        assertEquals("City", preferencesManager.getUserCity())
    }
}
