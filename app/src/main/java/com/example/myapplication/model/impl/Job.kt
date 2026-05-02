package com.example.myapplication.model.impl

import com.example.myapplication.model.api.IJob
import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
open class Job(
    override var id: String = "",
    override var type: String = "General",
    override var title: String = "",
    override var description: String = "",
    override var city: String = "",
    override var address: String = "",
    override var providerId: String = "",
    override var providerName: String = "",
    override var providerPhone: String = "",
    override var countOfPeople: Int = 1,
    override var laborCostPerPerson: Double = 0.0,
    override var requirements: String = "",
    override var postedAt: Long = System.currentTimeMillis()
) : IJob {
    // Required for Firebase
    constructor() : this("", "General", "", "", "", "", "", "", "", 1, 0.0, "", System.currentTimeMillis())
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
