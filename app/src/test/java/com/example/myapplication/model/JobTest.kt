package com.example.myapplication.model

import com.example.myapplication.model.impl.Job
import com.example.myapplication.model.impl.FarmingJob
import com.example.myapplication.model.impl.ElectricianJob
import com.example.myapplication.model.impl.ConstructionJob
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
    }

    @Test
    fun `job property assignment works`() {
        val job = Job()
        job.title = "Plumber"
        job.laborCostPerPerson = 1200.50
        
        assertEquals("Plumber", job.title)
        assertEquals(1200.50, job.laborCostPerPerson, 0.0)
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
