package com.rozgaadi.model

import com.rozgaadi.model.impl.User
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class UserTest {

    @Test
    fun `user constructor sets default values`() {
        val user = User()
        assertEquals("", user.username)
        assertEquals(0, user.seenNearbyJobsCount)
        assertNull(user.latitude)
        assertNull(user.longitude)
    }

    @Test
    fun `user property assignment works`() {
        val user = User()
        user.latitude = 12.34
        user.longitude = 56.78
        assertEquals(12.34, user.latitude!!, 0.001)
        assertEquals(56.78, user.longitude!!, 0.001)
    }

    @Test
    fun `getFormattedRegistrationDate returns expected format`() {
        val calendar = Calendar.getInstance()
        calendar.set(2023, Calendar.JANUARY, 1)
        val user = User(createdAt = calendar.timeInMillis)
        
        val date = user.getFormattedRegistrationDate()
        assertTrue(date.contains("2023"))
        assertTrue(date.contains("January"))
    }

    @Test
    fun `user secondary constructor works correctly`() {
        val user = User()
        assertEquals("", user.id)
        assertEquals(0, user.seenNearbyJobsCount)
    }
}
