package com.rozgaadi.model.impl

import com.rozgaadi.model.api.IJob
import com.google.firebase.database.IgnoreExtraProperties
import androidx.compose.runtime.Stable

@Stable
@IgnoreExtraProperties
open class Job(
    override var id: String = "",
    override var type: String = "General",
    override var title: String = "",
    override var description: String = "",
    override var city: String = "",
    override var address: String = "",
    override var geohash: String? = null,
    override var latitude: Double? = null,
    override var longitude: Double? = null,
    override var providerId: String = "",
    override var providerName: String = "",
    override var providerPhone: String = "",
    override var secondaryPhone: String = "",
    override var countOfPeople: Int = 1,
    override var laborCostPerPerson: Double = 0.0,
    override var requirements: String = "",
    override var postedAt: Long = System.currentTimeMillis(),
    override var status: String = "Open",
    override var assignedWorkerId: String? = null,
    @get:com.google.firebase.database.Exclude
    var distanceKm: Double? = null
) : IJob {
    // Required for Firebase
    constructor() : this("", "General", "", "", "", "", null, null, null, "", "", "", "", 1, 0.0, "", System.currentTimeMillis(), "Open", null)
}
