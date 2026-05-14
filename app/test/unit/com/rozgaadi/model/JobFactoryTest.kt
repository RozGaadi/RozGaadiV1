package com.example.myapplication.model

import com.example.myapplication.model.impl.JobFactory
import org.junit.Assert.*
import org.junit.Test

class JobFactoryTest {

    @Test
    fun `createJob returns correct job type`() {
        val farmingJob = JobFactory.createJob("Farming")
        assertEquals("Farming", farmingJob.type)
        
        val electricianJob = JobFactory.createJob("Electrician")
        assertEquals("Electrician", electricianJob.type)
        
        val generalJob = JobFactory.createJob("Unknown")
        assertEquals("General", generalJob.type)
    }

    @Test
    fun `availableTypes contains expected types`() {
        val expected = listOf("Farming", "Electrician", "Construction", "General")
        assertEquals(expected, JobFactory.availableTypes)
    }
}
