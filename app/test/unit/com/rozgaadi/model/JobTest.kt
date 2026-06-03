package com.rozgaadi.model

import com.rozgaadi.model.impl.Job
import com.rozgaadi.model.impl.FarmingJob
import com.rozgaadi.model.impl.ElectricianJob
import com.rozgaadi.model.impl.ConstructionJob
import org.junit.Assert.*
import org.junit.Test

class JobTest {

    @Test
    fun `job constructor sets default values correctly`() {
        val job = Job()
        
        assertEquals("General", job.type)
        assertEquals("Open", job.status)
        assertEquals(1, job.countOfPeople)
        assertEquals(0.0, job.laborCostPerPerson, 0.0)
        assertNull(job.latitude)
        assertNull(job.longitude)
    }

    @Test
    fun `job property assignment works`() {
        val job = Job()
        job.title = "Plumber"
        job.laborCostPerPerson = 1200.50
        job.latitude = 28.6139
        job.longitude = 77.2090
        
        assertEquals("Plumber", job.title)
        assertEquals(1200.50, job.laborCostPerPerson, 0.0)
        assertEquals(28.6139, job.latitude!!, 0.0001)
        assertEquals(77.2090, job.longitude!!, 0.0001)
    }

    @Test
    fun `FarmingJob has correct type`() {
        val job = FarmingJob()
        assertEquals("Farming", job.type)
    }

    @Test
    fun `ElectricianJob has correct type`() {
        val job = ElectricianJob()
        assertEquals("Electrician", job.type)
    }

    @Test
    fun `ConstructionJob has correct type`() {
        val job = ConstructionJob()
        assertEquals("Construction", job.type)
    }
}
