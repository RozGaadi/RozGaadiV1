package com.example.myapplication.model.impl

import com.google.firebase.database.IgnoreExtraProperties
import androidx.compose.runtime.Stable

@Stable
@IgnoreExtraProperties
data class JobApplication(
    var id: String = "",
    var jobId: String = "",
    var jobTitle: String = "",
    var providerId: String = "",
    var workerId: String = "",
    var workerName: String = "",
    var workerPhone: String = "",
    var providerPhone: String = "",
    var status: String = "Pending",
    var appliedAt: Long = System.currentTimeMillis()
) {
    // Required for Firebase
    constructor() : this("", "", "", "", "", "", "", "", "Pending", System.currentTimeMillis())
}
