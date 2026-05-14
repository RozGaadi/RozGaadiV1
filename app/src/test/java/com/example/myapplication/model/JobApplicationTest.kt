package com.example.myapplication.model

import com.example.myapplication.model.impl.JobApplication
import org.junit.Assert.*
import org.junit.Test

class JobApplicationTest {

    @Test
    fun `job application constructor sets default values`() {
        val app = JobApplication()
        assertEquals("", app.id)
        assertEquals("Pending", app.status)
        assertTrue(app.appliedAt > 0)
    }

    @Test
    fun `job application property assignment works`() {
        val app = JobApplication()
        app.id = "app_1"
        app.jobTitle = "Software Engineer"
        app.status = "Accepted"
        
        assertEquals("app_1", app.id)
        assertEquals("Software Engineer", app.jobTitle)
        assertEquals("Accepted", app.status)
    }
}
