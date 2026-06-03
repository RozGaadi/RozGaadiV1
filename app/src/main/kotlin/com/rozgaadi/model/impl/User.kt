package com.rozgaadi.model.impl

import com.google.firebase.database.IgnoreExtraProperties

@IgnoreExtraProperties
data class User(
    var id: String = "",
    var username: String = "",
    var email: String = "",
    var mobileNumber: String = "",
    var address: String = "",
    var latitude: Double? = null,
    var longitude: Double? = null,
    var seenNearbyJobsCount: Int = 0,
    var seenApprovalsCount: Int = 0,
    var seenHiringInterestsCount: Int = 0,
    var createdAt: Long = System.currentTimeMillis()
) {
    constructor() : this("", "", "", "", "", null, null, 0, 0, 0, System.currentTimeMillis())

    fun getFormattedRegistrationDate(): String {
        val sdf = java.text.SimpleDateFormat("MMMM yyyy", java.util.Locale.getDefault())
        return sdf.format(java.util.Date(createdAt))
    }
}
