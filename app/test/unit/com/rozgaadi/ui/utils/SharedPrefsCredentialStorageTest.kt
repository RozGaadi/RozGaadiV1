package com.rozgaadi.ui.utils

import android.content.Context
import android.content.SharedPreferences
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test

class SharedPrefsCredentialStorageTest {

    private lateinit var context: Context
    private lateinit var sharedPrefs: SharedPreferences
    private lateinit var editor: SharedPreferences.Editor
    private lateinit var storage: SharedPrefsCredentialStorage

    @Before
    fun setup() {
        context = mockk()
        sharedPrefs = mockk()
        editor = mockk()

        every { context.getSharedPreferences("RozGaadiSecurePrefs", Context.MODE_PRIVATE) } returns sharedPrefs
        every { sharedPrefs.edit() } returns editor
        
        // Mock fluent API of Editor
        every { editor.putString(any(), any()) } returns editor
        every { editor.putBoolean(any(), any()) } returns editor
        every { editor.remove(any()) } returns editor
        every { editor.apply() } returns Unit
        
        storage = SharedPrefsCredentialStorage(context)
    }

    @Test
    fun `saveCredentials saves to shared preferences`() {
        storage.saveCredentials("user", "pass")
        
        verify { editor.putString("u_name", "user") }
        verify { editor.putString("u_pass", "pass") }
        verify { editor.putBoolean("rem_me", true) }
        verify { editor.apply() }
    }

    @Test
    fun `clearCredentials removes from shared preferences`() {
        storage.clearCredentials()
        
        verify { editor.remove("u_name") }
        verify { editor.remove("u_pass") }
        verify { editor.putBoolean("rem_me", false) }
        verify { editor.apply() }
    }

    @Test
    fun `getSavedUsername returns value from prefs`() {
        every { sharedPrefs.getString("u_name", null) } returns "test_user"
        assertEquals("test_user", storage.getSavedUsername())
    }

    @Test
    fun `getSavedPassword returns value from prefs`() {
        every { sharedPrefs.getString("u_pass", null) } returns "test_pass"
        assertEquals("test_pass", storage.getSavedPassword())
    }

    @Test
    fun `isRememberMeEnabled returns value from prefs`() {
        every { sharedPrefs.getBoolean("rem_me", false) } returns true
        assertTrue(storage.isRememberMeEnabled())
    }

    @Test
    fun `saveUserCity saves to shared preferences`() {
        storage.saveUserCity("Noida")
        verify { editor.putString("u_city", "Noida") }
        verify { editor.apply() }
    }

    @Test
    fun `getUserCity returns value from prefs`() {
        every { sharedPrefs.getString("u_city", null) } returns "Noida"
        assertEquals("Noida", storage.getUserCity())
    }
}
