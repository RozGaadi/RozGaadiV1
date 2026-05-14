package com.example.myapplication.model

import com.example.myapplication.model.impl.User
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class UserTest {

    @Test
    fun `user constructor sets default values`() {
        val user = User()
        assertEquals("", user.username)
        assertEquals(0, user.seenNearbyJobsCount)
    }

    @Test
    fun `getFormattedRegistrationDate returns expected format`() {
        val calendar = Calendar.getInstance()
        calendar.set(2023, Calendar.JANUARY, 1)
        val user = User(createdAt = calendar.timeInMillis)
        
        // This might depend on locale, but let's assume default is fine for a generic check
        val date = user.getFormattedRegistrationDate()
        assertTrue(date.contains("2023"))
        assertTrue(date.contains("January"))
    }
}
