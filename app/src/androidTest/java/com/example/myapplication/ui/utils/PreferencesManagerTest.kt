package com.example.myapplication.ui.utils

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.Assert.*
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Instrumented test for PreferencesManager.
 * Runs on an Android device/emulator to verify actual SharedPreferences interaction.
 */
@RunWith(AndroidJUnit4::class)
class PreferencesManagerTest {

    private lateinit var preferencesManager: PreferencesManager

    @Before
    fun setup() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        preferencesManager = PreferencesManager(context)
        // Ensure clean state before each test
        preferencesManager.clearCredentials()
    }

    @Test
    fun saveCredentials_persistsValuesAcrossInstances() {
        val username = "testUser"
        val password = "password123"
        
        preferencesManager.saveCredentials(username, password)
        
        // Simulate app restart by creating a new instance
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val newManager = PreferencesManager(context)
        
        assertEquals(username, newManager.getSavedUsername())
        assertEquals(password, newManager.getSavedPassword())
        assertTrue(newManager.isRememberMeEnabled())
    }

    @Test
    fun saveUserCity_persistsCorrectly() {
        val city = "Noida"
        preferencesManager.saveUserCity(city)
        
        assertEquals(city, preferencesManager.getUserCity())
    }

    @Test
    fun clearCredentials_removesData() {
        preferencesManager.saveCredentials("user", "pass")
        preferencesManager.clearCredentials()
        
        assertNull(preferencesManager.getSavedUsername())
        assertNull(preferencesManager.getSavedPassword())
        assertFalse(preferencesManager.isRememberMeEnabled())
    }
}
