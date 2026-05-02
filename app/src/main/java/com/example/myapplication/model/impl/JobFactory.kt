package com.example.myapplication.model.impl

object JobFactory {
    val availableTypes = listOf("Farming", "Electrician", "Construction", "General")

    fun createJob(type: String): Job {
        return when (type) {
            "Farming" -> FarmingJob()
            "Electrician" -> ElectricianJob()
            "Construction" -> ConstructionJob()
            else -> Job()
        }
    }
}
