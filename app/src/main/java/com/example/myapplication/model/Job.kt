package com.example.myapplication.model

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
open class Job(
    var id: String = "",
    var type: String = "General",
    var title: String = "",
    var description: String = "",
    var city: String = "",
    var providerId: String = "",
    var providerName: String = "",
    var countOfPeople: Int = 1,
    var laborCostPerPerson: Double = 0.0
) {
    // Required for Firebase
    constructor() : this("", "General", "", "", "", "", "", 1, 0.0)
}

class FarmingJob : Job {
    constructor() : super() {
        type = "Farming"
    }
}

class ElectricianJob : Job {
    constructor() : super() {
        type = "Electrician"
    }
}

class ConstructionJob : Job {
    constructor() : super() {
        type = "Construction"
    }
}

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
